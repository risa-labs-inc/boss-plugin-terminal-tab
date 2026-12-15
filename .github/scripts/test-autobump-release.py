#!/usr/bin/env python3
"""Run the actual publish shell block with local git/gh doubles, without network writes."""

import json
import os
from pathlib import Path
import subprocess
import tempfile
import textwrap
import unittest


ROOT = Path(__file__).resolve().parents[2]
WORKFLOW = ROOT / ".github/workflows/bossterm-autobump.yml"


def publish_script():
    step = WORKFLOW.read_text().split("      - name: Open, merge & release\n", 1)[1]
    return textwrap.dedent(step.split("        run: |\n", 1)[1])


GH_DOUBLE = r'''#!/usr/bin/env python3
import json
import os
import sys

args = sys.argv[1:]
with open(os.environ["COMMAND_LOG"], "a") as log:
    log.write(json.dumps(args) + "\n")
if args[:2] == ["pr", "list"]:
    print(os.environ.get("EXISTING_PR", ""))
elif args[:2] == ["pr", "merge"]:
    if os.environ.get("MERGE_FAIL") == "true":
        sys.exit("merge rejected")
    # gh merges remotely first, then tries local branch cleanup unless --repo was explicit.
    # A pinned SHA checkout does not contain the origin/main ref that cleanup needs.
    if "--delete-branch" in args and "--repo" not in args:
        sys.exit("fatal: 'origin/main' is not a commit and a branch 'main' cannot be created from it")
elif args[:2] not in (["auth", "setup-git"], ["pr", "create"], ["workflow", "run"]):
    sys.exit("unexpected gh command: " + repr(args))
'''


class AutoBumpReleaseTest(unittest.TestCase):
    def run_publish(self, **overrides):
        with tempfile.TemporaryDirectory(prefix="autobump-release-test-") as directory:
            scratch = Path(directory)
            binaries = scratch / "bin"
            binaries.mkdir()
            (binaries / "gh").write_text(GH_DOUBLE)
            # No real checkout is modified, and no git transport can run.
            (binaries / "git").write_text("#!/usr/bin/env bash\nexit 0\n")
            for path in binaries.iterdir():
                path.chmod(0o755)
            log = scratch / "commands.jsonl"
            log.touch()
            (scratch / "pr-body.md").write_text("Test bump\n")
            env = dict(os.environ, PATH=str(binaries) + os.pathsep + os.environ["PATH"])
            env.update(
                GITHUB_REPOSITORY="example/terminal-tab",
                NEW_BT="1.2.185", NEW_PLUGIN="2.5.119",
                DRY_RUN="false", VALIDATION_OUTCOME="success",
                VALIDATION_URL="https://example.invalid/test-run",
                COMMAND_LOG=str(log), EXISTING_PR="", MERGE_FAIL="false",
            )
            env.update(overrides)
            result = subprocess.run(
                ["bash", "-c", publish_script()], cwd=scratch, env=env,
                text=True, capture_output=True, timeout=10,
            )
            return result, [json.loads(line) for line in log.read_text().splitlines()]

    def test_validated_bump_dispatches_after_remote_merge_in_pinned_checkout(self):
        result, commands = self.run_publish()
        self.assertEqual(0, result.returncode, result.stderr)
        merge = next(command for command in commands if command[:2] == ["pr", "merge"])
        dispatch = next(command for command in commands if command[:2] == ["workflow", "run"])
        self.assertLess(commands.index(merge), commands.index(dispatch))
        for command in (merge, dispatch):
            self.assertEqual("example/terminal-tab", command[command.index("--repo") + 1])
        self.assertIn("--delete-branch", merge)
        self.assertEqual("main", dispatch[dispatch.index("--ref") + 1])

    def test_rejected_merge_never_dispatches_release(self):
        result, commands = self.run_publish(MERGE_FAIL="true")
        self.assertNotEqual(0, result.returncode)
        self.assertFalse(any(command[:2] == ["workflow", "run"] for command in commands))

    def test_dry_run_opens_pr_without_merge_or_release(self):
        result, commands = self.run_publish(DRY_RUN="true")
        self.assertEqual(0, result.returncode, result.stderr)
        self.assertTrue(any(command[:2] == ["pr", "create"] for command in commands))
        self.assert_no_publish(commands)

    def test_failed_validation_opens_draft_without_merge_or_release(self):
        result, commands = self.run_publish(VALIDATION_OUTCOME="failure")
        self.assertEqual(0, result.returncode, result.stderr)
        create = next(command for command in commands if command[:2] == ["pr", "create"])
        self.assertIn("--draft", create)
        self.assert_no_publish(commands)

    def test_existing_pr_never_bypasses_review_or_dispatches_release(self):
        result, commands = self.run_publish(EXISTING_PR="129")
        self.assertEqual(0, result.returncode, result.stderr)
        self.assertEqual(1, len(commands))
        self.assert_no_publish(commands)

    def assert_no_publish(self, commands):
        self.assertFalse(any(command[:2] == ["pr", "merge"] for command in commands))
        self.assertFalse(any(command[:2] == ["workflow", "run"] for command in commands))


if __name__ == "__main__":
    unittest.main(verbosity=2)
