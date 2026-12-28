# Host integration

Fluorite is a compiled Skill with changes to shared host surfaces. Resolve the source revision, compare it with the actual target and merge the project binding without replacing other entries in `.skill/skills.json`. Keep other projects’ bindings independent.

A preview reports the installed module. A staged change belongs to the working tree. Only an installed and verified update establishes the active edition. Do not infer it from a successful fetch or build.

For upgrades and removal, compare the original host, previous changes and live project. Preserve unrelated work. Check native registration, resources and dependencies in the final tree even if they were unchanged in the incoming patch. Resolve overlapping behavior before using the [build and verification tools](../DEVELOPMENT.md).
