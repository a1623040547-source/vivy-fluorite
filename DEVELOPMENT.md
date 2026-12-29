# Adapting Fluorite

Read the [host contract at the package baseline](https://github.com/a1623040547-source/Vivy/blob/14b626cb478e3db0441ad717e885b4b7e61c530b/ARCHITECTURE.md) and [integration boundaries](tasks/architecture.md). The package targets Vivy `14b626c`. A later checkout may require a new adaptation.

## Source layout

Edit existing host components through `overlay.patch`. New components and artwork live in `overlay/`, launcher and startup resources in `design/identity/android/`, and the manifest, pages and tools in `application/skills/fluorite/`. Regenerate `dist/` from these inputs.

Use Python 3.9+, Git and a local Vivy clone containing the baseline. Run from this repository root.

```sh
python3 tools/package.py ../vivy --check
python3 tools/test_package.py ../vivy
python3 tools/test_adapt.py base.apk
python3 tools/check_embedded.py base.apk themed.apk --restored restored.apk
```

Omit `--check` to write the package. For two revisions on the same host base, use `python3 tools/increment.py ../vivy PREVIOUS_COMMIT OUTPUT`.

## Review an adaptation

Use the unmodified original host as `base.apk` and the installed target as `current.apk`. Supply `--previous` only for an installed theme whose actual patch can be reproduced on that base. For a customized version, recover the original source and local edits first.

```sh
python3 tools/adapt.py base.apk current.apk review.patch
python3 tools/adapt.py base.apk current.apk upgrade.patch --previous installed.patch
python3 tools/adapt.py base.apk current.apk removal.patch --previous installed.patch --remove
```

These are review diffs, unsuitable for first-time import. The tool compares project bindings, text and binary assets offline. Conflicts stop output. Review pending edits separately in the live project. Rebuild and check the [user journeys](tasks/product.md) before accepting the result.

[Verification evidence](tasks/verification.md)
