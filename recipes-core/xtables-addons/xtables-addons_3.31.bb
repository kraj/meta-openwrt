SUMMARY = "non-mainline-kernel netfilter extensions"
DESCRIPTION = "Xtables-addons contains a set of possibly useful but not included in the mainline kernel nefilter extensions"
LICENSE = "GPL-2.0-only"
LIC_FILES_CHKSUM = "file://LICENSE;md5=751419260aa954499f7abaabaa882bbe"
DEPENDS = "virtual/kernel iptables"

inherit autotools kernel-module-split module-base pkgconfig

CFLAGS:append:toolchain-clang = " -Wno-error=implicit-function-declaration"

SRC_URI = " \
          git://codeberg.org/jengelh/xtables-addons.git;protocol=https;branch=master;tag=v${PV} \
          file://001-fix-kernel-version-detection.patch \
          file://100-add-rtsp-conntrack.patch \
          file://101-rtsp-adapt-to-linux-7.2-helper-api.patch \
          file://200-add-lua-packetscript.patch \
          file://202-add-lua-autoconf.patch \
          file://203-lua-use-ccflags-y.patch \
          file://204-lua-stop-using-strncpy.patch \
          file://500-add_missing_prototypes.patch \
          file://400-fix-IFF_LOWER_UP-musl.patch \
          file://0001-Unset-LDFLAGS-for-kernel-modules.patch \
          "
SRCREV = "17d1e934408f2802204b0fb03f96522dc32f5c96"

UPSTREAM_CHECK_GITTAGREGEX = "v(?P<pver>\d+(\.\d+)+)"

MODULES_MODULE_SYMVERS_LOCATION = "../${BP}/extensions"

EXTRA_OECONF = "--with-kbuild=${STAGING_KERNEL_DIR}"

do_compile:prepend () {
    # install additional empty wrappers
    touch ${S}/extensions/LUA/lua/include/stdarg.h
    touch ${S}/extensions/LUA/lua/include/stddef.h
}

EXTRA_OEMAKE = "M=${S}/extentions DESTDIR=${D} V=1"
# The kernel sub-make uses ${CROSS_COMPILE}gcc, not KERNEL_CC; pass its
# prefix maps so kernel header paths do not leak into the modules
export KCFLAGS = "-ffile-prefix-map=${STAGING_KERNEL_DIR}=${KERNEL_SRC_PATH} \
                  -ffile-prefix-map=${STAGING_KERNEL_BUILDDIR}=${KERNEL_SRC_PATH}"
MODULES_INSTALL_TARGET = "install"
# make_scripts requires kernel source directory to create
# kernel scripts
do_make_scripts[depends] += "virtual/kernel:do_shared_workdir"

FILES:${PN} += "${libexecdir}/xtables-addons ${sbindir}/iptaccount ${libdir}/libxt_ACCOUNT_cl.so.* ${libdir}/iptables"

RDEPENDS:${PN} += "perl"

# modules_install always uses <prefix>/lib/modules; follow usrmerge
do_install:append() {
    if [ -d ${D}/lib/modules ] && [ "${nonarch_base_libdir}" != "/lib" ]; then
        install -d ${D}${nonarch_base_libdir}
        mv ${D}/lib/modules ${D}${nonarch_base_libdir}/
        rmdir ${D}/lib
    fi
}
