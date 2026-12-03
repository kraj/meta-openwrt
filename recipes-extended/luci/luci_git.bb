# Copyright (C) 2015 Khem Raj <raj.khem@gmail.com>
# Released under the MIT license (see COPYING.MIT for the terms)

DESCRIPTION = "OpenWrt LuCI web user interface"
HOMEPAGE = "https://github.com/openwrt/luci"
LICENSE = "Apache-2.0"
LIC_FILES_CHKSUM = "file://LICENSE;md5=2b42edef8fa55315f34f2370b4715ca9"
SECTION = "base"

DEPENDS = "json-c libubox libnl lua5.1 iwinfo openssl virtual/crypt"
RDEPENDS:${PN} = "lua5.1 lucihttp cgi-io"

SRCREV = "709d48b72657084a27db1fb6fc0a4a4e8939552f"

SRC_URI = "git://github.com/openwrt/luci.git;branch=openwrt-22.03;protocol=https \
           file://cmake.patch"

inherit cmake openwrt pkgconfig

prefix = ""
includedir = "/usr/include"
bindir = "/usr/bin"
libdir = "/usr/${baselib}"

OECMAKE_C_FLAGS += "-I${STAGING_INCDIR}/libnl3 -DDESTDIR=${D}"


FILES:${PN} += "/www ${base_libdir} /usr/share /usr/libexec"

# The LuCI install rules put files in /sbin and /lib, and prefix = "" makes
# ${base_sbindir} and ${base_libdir} point there too; follow usrmerge
do_install:append() {
    if ${@bb.utils.contains('DISTRO_FEATURES', 'usrmerge', 'true', 'false', d)}; then
        for dir in sbin lib; do
            if [ -d ${D}/$dir ]; then
                install -d ${D}/usr/$dir
                cp -dR --preserve=mode,links ${D}/$dir/. ${D}/usr/$dir/
                rm -rf ${D}/$dir
            fi
        done
    fi
}

FILES:${PN} += "${@bb.utils.contains('DISTRO_FEATURES', 'usrmerge', '/usr/sbin /usr/lib/upgrade', '', d)}"
