# Quran repository guidance

This Android app combines a Qur'an reader, prayer-time alarms, a qibla compass, and sunrise and sunset direction screens. It runs offline, including the alarm notification’s place name from bundled BIG boundaries. Prayer calculations are designed for Indonesia and follow the app's Kemenag RI conventions.

- Modul aplikasi `:app` memakai mesin hisab Kotlin Multiplatform dari `:shared`. The app namespace and application ID are `com.quran.kiblat.salat`.
- The app uses Java 25 and one C++17/Oboe library. UI memakai Kotlin, Jetpack Compose Material 3 dan Navigation Compose tanpa XML Views, View Binding atau Fragment. Pemutaran memakai framework MediaPlayer/MediaSession dan core library desugaring.
- Write identifiers, comments, and UI strings in Indonesian. Follow the existing naming conventions (`Aktivitas*` for activities, `Fragmen*` for fragments, `Servis*` for services, `Siaran*` for receivers, and words such as `jadwal`, `lokasi`, and `waktu`). Keep the Indonesian maintainer guide in [README.md](README.md) current when behavior or setup changes.
- Run Android builds from the repository root with `./gradlew`. The usual debug gate is `./gradlew :app:assembleDebug`. See the app guidance for the release, lint, native and Java checks. Sumber aplikasi Kotlin ada di `app/src/main/kotlin` dan uji instrumentasi di `app/src/androidTest/kotlin`. `assembleDebugAndroidTest` memeriksa kompilasinya tanpa perangkat. Report the named offline checks and any device checks actually performed.

## Directory guidance

Read the guidance for any affected directories, including when starting Codex at the repository root.

- [app/AGENTS.md](app/AGENTS.md) covers build setup, signing and verification.
- [app/src/main/AGENTS.md](app/src/main/AGENTS.md) covers navigation, UI, location, preferences and permissions.
- [Alarm guidance](app/src/main/java/com/quran/kiblat/salat/alarm/AGENTS.md) covers scheduling, service and receiver compatibility, and device verification. Read it for manifest changes that affect alarms, too.
- [Hisab guidance](shared/AGENTS.md) covers astronomy, prayer calculations and the shared host tests. Read it for changes to `jadwal`, to calculation callers, or to the harness.
- [Native audio guidance](app/src/main/cpp/AGENTS.md) covers the C++ library and offline waveform verification. Read it for changes to `NadaT3.java` as well.
- [play-store/AGENTS.md](play-store/AGENTS.md) covers publishing, declarations and public disclosures. Consult it for manifest or location-data changes as well.

## Claude Code migration notes

The former `build-verifier` agent's checks are documented in the directory guidance. Codex supports [custom subagents](https://learn.chatgpt.com/docs/agent-configuration/subagents) via TOML under `.codex/agents/`. A separate verifier would need a Codex agent definition and a decision about which model and tools to use or inherit. The Claude `sonnet` pin and `Bash, Read, Grep` allowlist have no direct portable settings mapping.

The Claude post-edit hook parsed Claude's edit and shell payloads to compile Java/XML and C++/CMake changes and surface failures. The app guidance gives the equivalent manual checks. Automatic checks would need a [Codex PostToolUse hook](https://learn.chatgpt.com/docs/hooks) adapted to Codex edit-tool payloads and working-directory handling, then reviewed and trusted in Codex. The Claude hook configuration does not activate this workflow in Codex.

## graphify

Di PC pemilik, perintah tersedia di `C:/Users/muham/.venv/Scripts/graphify.exe`.
Gunakan executable itu langsung dari PowerShell jika `graphify` tidak ada di PATH;
aktivasi virtualenv tidak diperlukan dan tidak bertahan antarpemanggilan alat.
Ejaan executable adalah graphify, satu y.

This project has a knowledge graph at graphify-out/ with god nodes, community structure, and cross-file relationships.

When the user types `/graphify`, use the installed graphify skill or instructions before doing anything else.

Rules:
- When graphify-out/graph.json exists, run `graphify query "<question>"` before your first grep, search or source-file read for a codebase question, and put this rule in every subagent prompt that explores code. Read raw files only for lines the graph or an earlier read already located. Use `graphify path "<A>" "<B>"` for relationships and `graphify explain "<concept>"` for focused concepts. These return a scoped subgraph, usually much smaller than GRAPH_REPORT.md or raw grep output.
- Dirty graphify-out/ files are expected after hooks or incremental updates; dirty graph files are not a reason to skip graphify. Only skip graphify if the task is about stale or incorrect graph output, or the user explicitly says not to use it.
- If graphify-out/wiki/index.md exists, use it for broad navigation instead of raw source browsing.
- Read graphify-out/GRAPH_REPORT.md only for broad architecture review or when query/path/explain do not surface enough context.
- After modifying code, run `graphify update .` to keep the graph current (AST-only, no API cost).
- A committed graphify-out/graph.json is rewritten whole on every build, so a large diff to it in a pull request is expected. Do not flag it as churn or suggest skipping the graph rebuild or its hooks.
