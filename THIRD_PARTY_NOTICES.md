# Third-party notices

## MobileGlues

WinRender's first renderer-plugin build packages the unmodified MobileGlues
native backend from:

- Project: https://github.com/MobileGL-Dev/MobileGlues
- Pinned source commit: https://github.com/MobileGL-Dev/MobileGlues/commit/e341beb88fea57e9e4153d36efa0ba1333f77dc0
- Upstream version: 2.0.1
- License: GNU LGPL version 2.1

The MobileGlues library is built from that source during GitHub Actions. Its
license text is included with this repository. WinRender's launcher plugin
configuration is separate from the upstream renderer implementation.

## Local changes to MobileGlues

MobileGlues (LGPL-2.1) is built from commit e341beb88fea57e9e4153d36efa0ba1333f77dc0 with the patches in `patches/`, applied by `ci/prepare-mobileglues.sh`.
