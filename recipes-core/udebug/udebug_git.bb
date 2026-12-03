SUMMARY = "OpenWrt debug ring buffer service and client library"
HOMEPAGE = "https://git.openwrt.org/?p=project/udebug.git;a=summary"
LICENSE = "ISC"
LIC_FILES_CHKSUM = "file://debian/copyright;md5=aa5ce55e6b0244a9848daf46786dc986"
SECTION = "base"
DEPENDS = "libubox ubus ucode"

SRC_URI = "git://git.openwrt.org/project/udebug.git;protocol=https;branch=master"
SRCREV = "875e1a7af6ca9d86524d18169c3a79f4a1920053"
PV = "0.0+git"

inherit cmake pkgconfig openwrt openwrt-base-files openwrt-services

SRCREV_openwrt = "${OPENWRT_SRCREV}"

# OpenWrt versions the library with its source date
EXTRA_OECMAKE = "-DABIVERSION=20260116 -DRUNSTATEDIR=/run"

do_install:append() {
    install -Dm 0755 ${OPENWRT_BASEPATH}/package/libs/udebug/files/udebug.init ${D}${sysconfdir}/init.d/udebug
    install -Dm 0644 ${OPENWRT_BASEPATH}/package/libs/udebug/files/udebug.config ${D}${sysconfdir}/config/udebug
}

# libudebug has a soname; undo FILES_SOLIBSDEV = "" from openwrt.bbclass
FILES_SOLIBSDEV = "${libdir}/lib*${SOLIBSDEV}"

PACKAGES =+ "${PN}d ${PN}-cli ucode-mod-${PN}"

FILES:${PN}d = "${sbindir}/udebugd ${sysconfdir}/init.d/udebug ${sysconfdir}/config/udebug"
FILES:${PN}-cli = "${sbindir}/udebug"
FILES:ucode-mod-${PN} = "${libdir}/ucode/udebug.so"

CONFFILES:${PN}d = "${sysconfdir}/config/udebug"

RDEPENDS:${PN}-cli = "${PN}d ucode ucode-mod-${PN}"
