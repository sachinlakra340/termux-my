#!/usr/bin/env bash
# Run ONCE in your fork (repo root) to register the Termux:X11 native sources as git submodules,
# pinned to the exact commits termux-x11 uses. Afterwards: git commit && git push.
set -euo pipefail
cd "$(dirname "$0")/.."
B=lorie/src/main/cpp
add() { # path url sha
  rm -rf "$B/$1"
  git submodule add --force "$2" "$B/$1"
  git -C "$B/$1" checkout --quiet "$3"
  git add "$B/$1"
}
add bzip2       https://gitlab.com/bzip2/bzip2.git                      6a8690fc8d26c815e798c588f796eabe9d684cf0
add libepoxy    https://github.com/anholt/libepoxy                      c84bc9459357a40e46e2fec0408d04fbdde2c973
add libfontenc  https://gitlab.freedesktop.org/xorg/lib/libfontenc.git  780d1f6f192a331de7b298a96e23ebc44d2a884b
add libtirpc    https://github.com/alisw/libtirpc                       5ca4ca92f629d9d83e83544b9239abaaacf0a527
add libx11      https://gitlab.freedesktop.org/xorg/lib/libx11.git      b8d5a7046a98a244ee8ca3c9c07fd617c800dde2
add libxau      https://gitlab.freedesktop.org/xorg/lib/libxau.git      a9c65683e68b3a4349afee5d7673b393fb924d2e
add libxcvt     https://gitlab.freedesktop.org/xorg/lib/libxcvt.git     dd8631c61465cc0de5e476c7a98e56528d62b163
add libxdmcp    https://gitlab.freedesktop.org/xorg/lib/libxdmcp.git    1192d3bc407348ff316bd3bffc791b3ac73f591b
add libxfont    https://gitlab.freedesktop.org/xorg/lib/libxfont.git    975cc6526e892c6fad8fa49d0fef58565fbaa003
add libxkbfile  https://gitlab.freedesktop.org/xorg/lib/libxkbfile.git  42e5dedd7fd3c7c73f3870a8751893c03c1afc69
add libxshmfence https://gitlab.freedesktop.org/xorg/lib/libxshmfence.git 89f064748554e11832a3ec783945e1f4c7fe846e
add libxtrans   https://gitlab.freedesktop.org/xorg/lib/libxtrans.git   cf05ba4a10c90da2c63805a5375e983b174e28b0
add pixman      https://gitlab.freedesktop.org/pixman/pixman.git        9cc163c9da0fb4da430641715313d95a6ec466d9
add xkbcomp     https://gitlab.freedesktop.org/xorg/app/xkbcomp.git     2c7789785981ad1fce3858c726615b49293f7de0
add xorgproto   https://gitlab.freedesktop.org/xorg/proto/xorgproto.git 6d3907b6d5dc4aa7d7ee6ee5d7d8714e7466630b
add xserver     https://gitlab.freedesktop.org/xorg/xserver.git         7dbd8d0dd1929c2011009fd1770c8aa470df97fb
echo "Done. Now: git commit -m 'Add Termux:X11 submodules' && git push"
