import org.jetbrains.kotlin.gradle.dsl.JvmTarget
import java.util.zip.ZipFile

plugins {
    kotlin("jvm") version "2.3.0"
    id("org.jetbrains.compose") version "1.10.0"
    id("org.jetbrains.kotlin.plugin.compose") version "2.3.0"
}

group = "ai.rever.boss.plugin.dynamic"
// 2.1.0 signals the new contract: plugin bundles bossterm-compose privately;
// host no longer carries it. Independent release cadence from the host.
// 2.2.0: plugin now hosts the BossTerm MCP server ("bossconsole" endpoint),
// bundling ktor-server-cio + the MCP Kotlin SDK.
// 2.3.0: adds host-facing MCP tools (run_in_sidebar, cli) that drive the
// sidebar/Runner and boss:// deep-link verbs via BossTermMcpConfig.additionalTools.
// 2.3.4: bundles BossTerm 1.2.102 (command blocks, command palette, workflows,
// history search, session restore, left tab bar).
// 2.3.6: bundles BossTerm 1.2.104 (session sharing: self-hosted web viewer with
// device approval); adds zxing (QR in share dialog) to the bundle; wires the
// sharing lifecycle (SessionShareManager start/shutdown, onTabClosed) and
// surfaces approval requests as host toasts. Sharing defaults for the
// BossConsole profile: port 7700 (MCP owns 7677), remote mode "off".
// 2.3.8: bundles BossTerm 1.2.108 (E2E encryption for session sharing,
// Share-All-Windows scope, phone-grade web viewer UX).
// 2.3.10: bundles BossTerm 1.2.109 (web viewer: clickable links + touch text
// selection, Enter key + iOS soft-keyboard fixes for the on-screen key strip).
// 2.3.12: bundles BossTerm 1.2.111 (session sharing: one-click cloudflared
// install on Linux + "Fit host to my screen" embedder hook; CLI script now
// bundled under common/ so packaged apps can install the bossterm CLI).
// 2.3.15: auto-bumped bundled BossTerm to 1.2.112
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.112.md).
// 2.3.17: auto-bumped bundled BossTerm to 1.2.113
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.113.md).
// 2.3.19: auto-bumped bundled BossTerm to 1.2.114
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.114.md).
// 2.3.21: auto-bumped bundled BossTerm to 1.2.115
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.115.md).
// 2.3.23: auto-bumped bundled BossTerm to 1.2.116
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.116.md).
// 2.3.25: auto-bumped bundled BossTerm to 1.2.117
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.117.md).
// 2.3.27: auto-bumped bundled BossTerm to 1.2.118
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.118.md).
// 2.3.30: auto-bumped bundled BossTerm to 1.2.119
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.119.md).
// 2.3.32: auto-bumped bundled BossTerm to 1.2.120
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.120.md).
// 2.5.0: bridges plugin-contributed MCP tools onto the `boss` server — reads the
// host McpToolRegistry (boss-plugin-api 1.0.51) and mirrors each active plugin's
// tools onto the live MCP server via addTool/removeTool (see McpDynamicTools.kt),
// so `mcp__boss__*` gains/loses tools as plugins are enabled/disabled — and
// exposes McpServerController via registerPluginAPI (MCP server on/off +
// one-click CLI attach for the Plugin Manager's MCP tab; see
// McpServerControl.kt). No bundled-BossTerm change (still 1.2.120).
// 2.5.2: auto-bumped bundled BossTerm to 1.2.124
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.124.md).
// 2.5.4: auto-bumped bundled BossTerm to 1.2.125
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.125.md).
// 2.5.6: auto-bumped bundled BossTerm to 1.2.126
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.126.md).
// 2.5.11: auto-bumped bundled BossTerm to 1.2.128
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.128.md).
// 2.5.14: auto-bumped bundled BossTerm to 1.2.130
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.130.md).
// 2.5.16: auto-bumped bundled BossTerm to 1.2.131
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.131.md).
// 2.5.19: auto-bumped bundled BossTerm to 1.2.132
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.132.md).
// 2.5.21: auto-bumped bundled BossTerm to 1.2.133
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.133.md).
// 2.5.23: auto-bumped bundled BossTerm to 1.2.134
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.134.md).
// 2.5.25: auto-bumped bundled BossTerm to 1.2.136
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.136.md).
// 2.5.27: auto-bumped bundled BossTerm to 1.2.137
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.137.md).
// 2.5.29: auto-bumped bundled BossTerm to 1.2.138
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.138.md).
// 2.5.31: auto-bumped bundled BossTerm to 1.2.139
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.139.md).
// 2.5.33: auto-bumped bundled BossTerm to 1.2.140
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.140.md).
// 2.5.35: auto-bumped bundled BossTerm to 1.2.141
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.141.md).
// 2.5.39: auto-bumped bundled BossTerm to 1.2.142
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.142.md).
// 2.5.41: auto-bumped bundled BossTerm to 1.2.143
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.143.md).
// 2.5.44: auto-bumped bundled BossTerm to 1.2.144
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.144.md).
// 2.5.46: auto-bumped bundled BossTerm to 1.2.145
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.145.md).
// 2.5.48: auto-bumped bundled BossTerm to 1.2.146
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.146.md).
// 2.5.50: auto-bumped bundled BossTerm to 1.2.147
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.147.md).
// 2.5.52: auto-bumped bundled BossTerm to 1.2.148
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.148.md).
// 2.5.54: auto-bumped bundled BossTerm to 1.2.149
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.149.md).
// 2.5.57: auto-bumped bundled BossTerm to 1.2.150
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.150.md).
// 2.5.60: auto-bumped bundled BossTerm to 1.2.151
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.151.md).
// 2.5.62: auto-bumped bundled BossTerm to 1.2.152
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.152.md).
// 2.5.64: auto-bumped bundled BossTerm to 1.2.153
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.153.md).
// 2.5.66: auto-bumped bundled BossTerm to 1.2.154
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.154.md).
// 2.5.70: auto-bumped bundled BossTerm to 1.2.155
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.155.md).
// 2.5.75: auto-bumped bundled BossTerm to 1.2.156
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.156.md).
// 2.5.77: auto-bumped bundled BossTerm to 1.2.157
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.157.md).
// 2.5.79: auto-bumped bundled BossTerm to 1.2.158
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.158.md).
// 2.5.81: auto-bumped bundled BossTerm to 1.2.159
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.159.md).
// 2.5.83: auto-bumped bundled BossTerm to 1.2.160
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.160.md).
// 2.5.85: auto-bumped bundled BossTerm to 1.2.162
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.162.md).
// 2.5.90: auto-bumped bundled BossTerm to 1.2.163
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.163.md).
// 2.5.92: auto-bumped bundled BossTerm to 1.2.164
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.164.md).
// 2.5.94: auto-bumped bundled BossTerm to 1.2.165
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.165.md).
// 2.5.96: auto-bumped bundled BossTerm to 1.2.166
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.166.md).
// 2.5.99: auto-bumped bundled BossTerm to 1.2.167
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.167.md).
// 2.5.116: auto-bumped bundled BossTerm to 1.2.183
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.183.md).
// 2.5.118: auto-bumped bundled BossTerm to 1.2.184
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.184.md).
// 2.5.119: auto-bumped bundled BossTerm to 1.2.185
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.185.md).
version = "2.5.119"

java {
    toolchain {
        languageVersion.set(JavaLanguageVersion.of(17))
    }
}

kotlin {
    compilerOptions {
        jvmTarget.set(JvmTarget.JVM_17)
    }
}

// Auto-detect CI environment
val useLocalDependencies = System.getenv("CI") != "true"
val bossPluginApiPath = providers.gradleProperty("bossPluginApiPath").orNull ?: "../boss-plugin-api"
// Terminal-link destination requests require API 1.0.97 and the BOSS 9.5.34 host implementation.
// Compile against the declared minimum so newer symbols cannot silently bypass
// the compatibility gate. Keep both workflow pins aligned with this version.
val bossPluginApiVersion = "1.0.97"

/**
 * The api jar this plugin compiles against locally: exactly [bossPluginApiVersion], the
 * version the manifest gates on. CI downloads that same version, and `PluginManifestTest`
 * holds the two workflow pins and both manifest fields to it.
 *
 * There are two ways to get this wrong, one on each side, and this shape is the only one
 * that avoids both:
 *
 * - **Resolving whatever jar is newest silently raises the floor.** A symbol added to the
 *   api *after* the gate then compiles here, ships, and throws `NoSuchMethodError` on a
 *   host sitting at the declared minimum. A gate is only worth what the compile classpath
 *   proves, so the classpath has to be the floor, not the ceiling.
 * - **Naming a jar path and nothing else silently empties the classpath.**
 *   `compileOnly(files(...))` does not fail on a path that does not exist, so a jar that
 *   is not there turns every api symbol into "Unresolved reference 'api'" — around 40
 *   errors pointing at this plugin's source while the cause is a filename in this build
 *   script. That is exactly what the stale 1.0.55 pin did before it was replaced.
 *
 * So: pin the version, and make its absence say so, naming what is actually in the
 * directory. Resolved in a `provider` so the lookup runs at dependency-resolution time
 * rather than configuration time — `clean`, `help` and `tasks` still work in a checkout
 * with no sibling jar built, and only a compilation fails. (Clean under
 * `--configuration-cache` on Gradle 9.3: this runs while the task graph is calculated,
 * not at execution time, so it is not the unsupported `Project` access it resembles.)
 */
val bossPluginApiLibsDir = file("$bossPluginApiPath/build/libs")

val pinnedLocalApiJar = provider {
    bossPluginApiLibsDir.resolve("boss-plugin-api-$bossPluginApiVersion.jar").takeIf { it.isFile }
        ?: error(
            "No boss-plugin-api-$bossPluginApiVersion.jar in $bossPluginApiLibsDir " +
                "(found: ${bossPluginApiLibsDir.list()?.sorted()?.joinToString()?.ifEmpty { null } ?: "nothing"}). " +
                "This plugin compiles against the api version it gates on, so the newest jar " +
                "in that directory is deliberately not a substitute: build v$bossPluginApiVersion " +
                "in the sibling boss-plugin-api checkout, or raise bossPluginApiVersion here " +
                "together with plugin.json and both workflow pins — PluginManifestTest checks " +
                "that they all agree.",
        )
}

// BossTerm version is now private to this plugin. Bumping bossterm only
// requires re-releasing this plugin, not BossConsole.
// 1.2.185: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.185.md).
// 1.2.184: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.184.md).
// 1.2.183: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.183.md).
// 1.2.167: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.167.md).
// 1.2.166: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.166.md).
// 1.2.165: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.165.md).
// 1.2.164: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.164.md).
// 1.2.163: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.163.md).
// 1.2.162: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.162.md).
// 1.2.160: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.160.md).
// 1.2.159: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.159.md).
// 1.2.158: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.158.md).
// 1.2.157: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.157.md).
// 1.2.156: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.156.md).
// 1.2.155: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.155.md).
// 1.2.154: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.154.md).
// 1.2.153: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.153.md).
// 1.2.152: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.152.md).
// 1.2.151: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.151.md).
// 1.2.150: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.150.md).
// 1.2.149: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.149.md).
// 1.2.148: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.148.md).
// 1.2.147: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.147.md).
// 1.2.146: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.146.md).
// 1.2.145: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.145.md).
// 1.2.144: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.144.md).
// 1.2.143: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.143.md).
// 1.2.142: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.142.md).
// 1.2.141 ships the `VoiceToolSource` seam this plugin now implements: an
// embedder can hand the in-app voice agent ("Call Boss") its own tool surface,
// and rename the call button via `callLabel`. See BossVoiceToolSource.kt.
// (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.141.md).
// 1.2.140: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.140.md).
// 1.2.139: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.139.md).
// 1.2.138: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.138.md).
// 1.2.137: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.137.md).
// 1.2.136: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.136.md).
// 1.2.134: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.134.md).
// 1.2.133: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.133.md).
// 1.2.132: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.132.md).
// 1.2.131: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.131.md).
// 1.2.130: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.130.md).
// 1.2.128: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.128.md).
// 1.2.126: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.126.md).
// 1.2.125: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.125.md).
// 1.2.124: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.124.md).
// 1.2.120: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.120.md).
// 1.2.119: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.119.md).
// 1.2.118: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.118.md).
// 1.2.117: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.117.md).
// 1.2.116: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.116.md).
// 1.2.115: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.115.md).
// 1.2.114: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.114.md).
// 1.2.113: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.113.md).
// 1.2.112: auto-bumped bundled BossTerm (release notes: https://github.com/kshivang/BossTerm/blob/main/docs/release-notes/v1.2.112.md).
// 1.2.111 bundles the bossterm CLI script under common/ so packaged apps can
// install the CLI (#287). 1.2.110 adds one-click cloudflared install on Linux
// and a "Fit host to my screen" embedder hook for session sharing — both
// session-sharing UX, no new Kotlin deps.
// 1.2.109 is web-viewer-only: clickable links + touch text selection, and
// Enter-key / iOS soft-keyboard fixes for the on-screen key strip (no new
// Kotlin deps — viewer.js/index.html ship inside the bundled compose-ui jar).
// 1.2.108 adds end-to-end encryption for session sharing; 1.2.107 adds a
// "Share All Windows" scope, phone-grade web-viewer UX, and window-fit
// reconciliation.
// 1.2.106 adds remote-session connection (mirror a remote BossTerm's tabs as
// local tabs); 1.2.105 adds live remote-mode switching, verified Cloudflare
// links, and viewer parity (resize/splits/focus/tabs).
// 1.2.104 adds session sharing (1.2.103 launch + 1.2.104 polish): a Ktor-hosted
// web viewer (xterm.js) with device-approval handshake, QR share dialog (new
// transitive dep com.google.zxing:core — bundled below), and optional remote
// exposure (Tailscale/Cloudflare). New ktor-client/server-websockets deps are
// covered by the existing `ktor-` bundle prefix. 1.2.102 added command blocks,
// command palette, workflows, history search, session restore; compose-ui
// compiles with -Xjvm-default=all (no $DefaultImpls bridges). 1.1.101 added
// the `bossterm.settings.dir` relocation hook this plugin relies on.
// Embedder contracts: onLastTabClosed fires only from TabController.closeTab/extractTab
// (never disposeAll), because TerminalTabComponent closes the host tab from it.
// SettingsManager saves synchronously to settings.json under bossterm.settings.dir:
// applyCollapsedTabStripDefault reads it back right after updateSetting.
// Includes host account isolation, relay tickets and account viewing preferences.
// Upstream owns the host-compatible FontUtils/ImageRenderer implementations.
// CurrentHostFontUtilsTest/CurrentHostImageRendererTest exercise the bundled classes.
val bosstermVersion = "1.2.185"

repositories {
    if (providers.gradleProperty("useLocalBossTerm").orNull == "true") {
        mavenLocal { content { includeGroup("com.risaboss") } }
    }
    google()
    mavenCentral()
    maven("https://maven.pkg.jetbrains.space/public/p/compose/dev")
}

// NOTE: the bundled ktor stays at bossterm's native version (3.3.2 client /
// 3.2.3 server), which is what the MCP Kotlin SDK 0.8.3 is built against. The
// host (BossConsole) is pinned to ktor 3.4.3 + kotlinx-serialization 1.9.0
// (the stack the MCP SDK supports), so the bundled ktor's parent-first
// kotlinx-serialization resolves to a matching 1.9.x — no encodeToSink / sse
// signature skew. Do NOT force ktor to 3.5.x here: the MCP SDK only supports
// ktor <= 3.3.x (its sse() signature differs in 3.5).

dependencies {
    if (useLocalDependencies) {
        // Local development: use boss-plugin-api JAR from sibling repo
        compileOnly(files(pinnedLocalApiJar))
    } else {
        // CI: use downloaded JAR
        compileOnly(files("build/downloaded-deps/boss-plugin-api.jar"))
    }

    // bossterm-compose is BUNDLED into the plugin JAR at runtime — it is NOT
    // on the host's classpath as of BossConsole 9.1.11. The plugin's
    // classloader resolves these classes from its own URLs; Compose Multiplatform
    // runtime classes still come from the host classloader (shared Compose
    // runtime — only one Window owner per JVM).
    implementation("com.risaboss:bossterm-compose:$bosstermVersion")

    // bossterm-core, for the command-block types `tabActivity` reads. It is already on the
    // runtime classpath and already bundled into the plugin jar (the filter below matches
    // "bossterm-core"), but a transitive dependency of an `implementation` dependency is not on
    // the COMPILE classpath - the same reason `compose.ui` is repeated for tests further down.
    // Without it, naming `CommandBlockTracker` fails on its supertype `CommandStateListener`.
    // compileOnly, so nothing is added to the jar that is not already there.
    compileOnly("com.risaboss:bossterm-core-jvm:$bosstermVersion")

    // Compose and its Skia/Skiko rendering runtime belong to BossConsole.
    // BossTerm passes Skia images into host Compose; bundling another copy breaks type identity.
    // Compose dependencies — compileOnly so we don't duplicate the host's
    // Compose runtime in the plugin JAR. The plugin's @Composable functions
    // run inside the host's Compose runtime via classloader parent delegation.
    compileOnly(compose.desktop.currentOs)
    compileOnly(compose.runtime)
    compileOnly(compose.ui)
    compileOnly(compose.foundation)
    compileOnly(compose.material)
    compileOnly(compose.materialIconsExtended)

    // Decompose for ComponentContext — provided by host
    compileOnly("com.arkivanov.decompose:decompose:3.3.0")
    compileOnly("com.arkivanov.essenty:lifecycle:2.5.0")

    // Coroutines — provided by host
    compileOnly("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")

    // Tests. The two runtime deps the host normally provides (boss-plugin-api,
    // coroutines) have to be real on the test classpath — `compileOnly` above
    // keeps them out of the JAR, which is right for shipping and useless for a
    // JVM test. bossterm-compose is already `implementation`, so the voice seam
    // (ExternalVoiceTool / VoiceToolPolicy) comes along for free.
    testImplementation(kotlin("test"))
    testImplementation("com.risaboss:bossterm-core-jvm:$bosstermVersion")
    testImplementation("org.jetbrains.kotlinx:kotlinx-coroutines-core:1.10.2")
    // The Compose compiler plugin runs over the test compilation too and refuses to
    // work without the runtime on the class path, even though no test touches a
    // composable. Test-scoped only, so it stays out of the plugin JAR (which is
    // built from runtimeClasspath).
    testImplementation(compose.runtime)
    testImplementation(compose.foundation)
    testImplementation(compose.material)
    // ui-graphics for androidx.compose.ui.graphics.Color: the theme-bridge test
    // constructs host colors, and a transitive dep of an `implementation` dep is
    // not on the test COMPILE classpath even though it is on the runtime one.
    testImplementation(compose.ui)
    @OptIn(org.jetbrains.compose.ExperimentalComposeLibrary::class)
    testImplementation(compose.uiTest)
    // The host supplies Skiko in production; standalone UI tests need the current OS native runtime.
    testRuntimeOnly(compose.desktop.currentOs)
    if (useLocalDependencies) {
        testImplementation(files(pinnedLocalApiJar))
    } else {
        testImplementation(files("build/downloaded-deps/boss-plugin-api.jar"))
    }
}

tasks.withType<Test>().configureEach {
    // CI logs show only "AssertionFailedError at File.kt:NN" by default; print the message, so a
    // failure on a runner nobody can reproduce locally (the Windows job) is diagnosable.
    testLogging { exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
    useJUnitPlatform()
    inputs.files(".github/workflows/build.yml", ".github/workflows/test.yml", ".github/workflows/bossterm-autobump.yml")
        .withPropertyName("pluginWorkflows")
        .withPathSensitivity(PathSensitivity.RELATIVE)
    dependsOn("buildPluginJar")
    systemProperty("pluginJar", layout.buildDirectory.file("libs/boss-plugin-terminal-tab-${version}.jar").get().asFile.absolutePath)
    systemProperty("pluginVersion", version.toString())
    systemProperty("bossPluginApiVersion", bossPluginApiVersion)
    systemProperty("pluginProjectDir", projectDir.absolutePath)
    val bossTermTestSettingsDir = layout.buildDirectory.dir("test-bossterm-settings").get().asFile
    systemProperty("bossterm.settings.dir", bossTermTestSettingsDir.absolutePath)
    doFirst {
        bossTermTestSettingsDir.deleteRecursively()
        check(bossTermTestSettingsDir.mkdirs()) {
            "Could not create isolated BossTerm test settings directory"
        }
    }
}

// Keep the diagnostic thin JAR from replacing the installable plugin artifact.
tasks.jar {
    archiveClassifier.set("thin")
    // The shared release workflow uploads build/libs/*.jar. Keep diagnostics out
    // of that directory so the store can only select the installable artifact.
    destinationDirectory.set(layout.buildDirectory.dir("diagnostic-libs"))
}

// Task to build plugin JAR with compiled classes + bossterm-compose bundled.
tasks.register<Jar>("buildPluginJar") {
    archiveFileName.set("boss-plugin-terminal-tab-${version}.jar")
    duplicatesStrategy = DuplicatesStrategy.EXCLUDE

    manifest {
        attributes(
            "Implementation-Title" to "BOSS Terminal Tab Plugin",
            "Implementation-Version" to version,
            "Main-Class" to "ai.rever.boss.plugin.dynamic.terminaltab.TerminalTabDynamicPlugin"
        )
    }

    // Include compiled classes
    from(sourceSets.main.get().output)

    // Bundle bossterm-compose + its transitive native-access deps (bossterm-core,
    // pty4j, JNA, ICU4J, purejavacomm). Compose Multiplatform / decompose /
    // kotlinx-coroutines / Material icons remain on the host classloader (the
    // plugin's classloader delegates to parent for them).
    //
    // Filename caveat: `com.risaboss:bossterm-compose-desktop` publishes its
    // JAR as `compose-ui-desktop-X.Y.Z.jar` (KMP target rename), so the filter
    // matches by content too. Since this plugin doesn't depend on
    // bosseditor-compose-desktop, there's no collision.
    from({
        configurations.runtimeClasspath.get().filter { jar ->
            val name = jar.name
            name.contains("bossterm-compose") ||
                name.contains("bossterm-core") ||
                name.startsWith("compose-ui-desktop-") ||  // bossterm-compose-desktop publishes under this name
                name.startsWith("pty4j-") ||
                name.startsWith("purejavacomm-") ||
                name.startsWith("jna-") ||
                name.startsWith("icu4j-") ||
                name.startsWith("trove4j-") ||
                // BossTerm's in-process MCP server (ai.rever.bossterm.compose.mcp.*)
                // runs on an embedded Ktor (CIO) server + the MCP Kotlin SDK.
                // These are `io.ktor.*` / `io.modelcontextprotocol.*` / `kotlinx.io.*`
                // packages — NOT in BossConsole's parent-first shared-package set,
                // so the plugin classloader resolves them child-first and they must
                // be bundled here. slf4j / kotlinx-serialization / kotlinx-coroutines
                // are deliberately omitted (parent-first; provided by the host).
                name.startsWith("ktor-") ||
                name.startsWith("kotlin-sdk-") ||
                name.startsWith("kotlinx-io-") ||
                // Transitive runtime deps of the MCP SDK + Ktor that are also
                // child-first (not host-shared) — without these the MCP server
                // dies at class-init with NoClassDefFoundError:
                //   kotlin-logging (io.github.oshai)      — MCP SDK logging
                //   kotlinx-collections-immutable          — MCP SDK
                //   kotlinx-datetime                       — MCP SDK
                //   atomicfu                               — Ktor/coroutines runtime
                //   typesafe config                        — Ktor server config
                name.startsWith("kotlin-logging") ||
                name.startsWith("kotlinx-collections-immutable") ||
                name.startsWith("kotlinx-datetime") ||
                name.startsWith("atomicfu") ||
                name.startsWith("config-") ||
                // QR-code rendering in BossTerm 1.2.104's share dialog uses
                // com.google.zxing:core, whose JAR is named `core-<ver>.jar` —
                // a bare `core-` name prefix would collide with core-common-/
                // core-proto- style artifacts, so match the gradle-cache PATH
                // segment instead (version- and filename-independent; also
                // catches the transitive zxing:javase if it ever appears).
                // zxing is not host-shared, so it must be bundled child-first.
                jar.path.replace('\\', '/').contains("/com.google.zxing/")
        }.map { zipTree(it) }
    })

    doLast {
        val pluginJar = archiveFile.get().asFile
        val requiredEntries = listOf(
            "ai/rever/bossterm/compose/EmbeddableTerminalKt.class",
            "ai/rever/bossterm/compose/TabbedTerminalKt.class",
            "com/pty4j/PtyProcess.class",
            "com/sun/jna/Native.class",
        )
        ZipFile(pluginJar).use { zip ->
            val missing = requiredEntries.filter { zip.getEntry(it) == null }
            check(missing.isEmpty()) {
                "Installable Terminal Tab JAR is missing bundled runtime entries: ${missing.joinToString()}"
            }
        }
    }
    // Inspect the final artifact, including classes pulled in transitively by BossTerm.
    // Never ship another owner of Compose's rendering classes or Skiko's native library.
    doLast {
        ZipFile(archiveFile.get().asFile).use { jar ->
            val forbidden = jar.entries().asSequence().map { it.name }.filter {
                it.startsWith("androidx/compose/") ||
                    it.startsWith("org/jetbrains/skia/") ||
                    it.startsWith("org/jetbrains/skiko/") ||
                    it.substringAfterLast('/').let { name ->
                        (name.startsWith("libskiko") || name.startsWith("skiko")) &&
                            (name.endsWith(".dylib") || name.endsWith(".so") || name.endsWith(".dll"))
                    }
            }.toList()
            check(forbidden.isEmpty()) {
                "Rendering runtime must be supplied by BossConsole, not the terminal plugin: $forbidden"
            }
        }
    }
}

// Sync version from build.gradle.kts into plugin.json (single source of truth).
// Declare `version` as a task input so a version-only bump invalidates the task —
// otherwise processResources stays UP-TO-DATE (its file inputs are unchanged) and
// ships a stale plugin.json whose version disagrees with the JAR filename.
tasks.processResources {
    inputs.property("pluginVersion", version)
    filesMatching("**/plugin.json") {
        filter { line ->
            line.replace(Regex(""""version"\s*:\s*"[^"]*""""), """"version": "$version"""")
        }
    }
}

tasks.build {
    dependsOn("buildPluginJar")
}
