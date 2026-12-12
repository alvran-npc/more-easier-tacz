# Forge 1.21.1 module status

This module is intentionally a `base` lifecycle project, not a ForgeGradle mod. As of 2026-12-12, TACZ's published 1.21.1 artifact is NeoForge-only, and Touhou Little Maid's published 1.21.1 file is NeoForge-only. No valid mandatory TACZ Forge 1.21.1 dependency can be declared or tested. Producing a Forge jar anyway would misrepresent compatibility.

The requested multi-loader repository layout is retained. When TACZ publishes a Forge 1.21.1 build, this module can be ported and then given its own `mods.toml`, registrations, and Forge event subscribers.
