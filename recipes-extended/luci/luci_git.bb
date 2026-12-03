# Copyright (C) 2015 Khem Raj <raj.khem@gmail.com>
# Released under the MIT license (see COPYING.MIT for the terms)

SUMMARY = "OpenWrt LuCI web user interface"
DESCRIPTION = "LuCI, the OpenWrt web interface: a ucode runtime served by \
uhttpd, a JavaScript client and rpcd backend plugins. The packages follow \
the luci-light collection of OpenWrt."
HOMEPAGE = "https://github.com/openwrt/luci"
LICENSE = "Apache-2.0 AND ISC"
LIC_FILES_CHKSUM = "file://LICENSE;md5=2b42edef8fa55315f34f2370b4715ca9 \
                    file://contrib/package/ucode-mod-html/src/html.c;beginline=1;endline=15;md5=133b48db6f9add0d019810d551a89607 \
                    file://libs/rpcd-mod-luci/src/luci.c;beginline=1;endline=17;md5=2da83330a860e3a27d026dfd693e5305 \
                    file://libs/rpcd-mod-rrdns/src/rrdns.c;beginline=1;endline=17;md5=51698ec734bc27d05c2cfa6b7a6b95c1 \
                    "
SECTION = "base"

DEPENDS = "iwinfo libnl-tiny libubox rpcd ubus uci ucode virtual/crypt"

LUCI_BRANCH = "openwrt-25.12"
SRC_URI = "git://github.com/openwrt/luci.git;branch=${LUCI_BRANCH};protocol=https \
           file://0001-luci-base-Pass-lcrypt-after-the-objects-when-linking.patch \
           file://luci-uhttpd.defaults \
           "
SRCREV = "3a0161e07f48d4c80e618c5ab402e2477eb8b43c"
PV = "25.12+git"

UPSTREAM_CHECK_COMMITS = "1"

inherit openwrt

# Module directories installed the way luci.mk does it; the package name is
# the directory name
LUCI_MODULES = "\
    modules/luci-base \
    modules/luci-mod-network \
    modules/luci-mod-status \
    modules/luci-mod-system \
    themes/luci-theme-bootstrap \
    applications/luci-app-firewall \
    protocols/luci-proto-ipv6 \
    protocols/luci-proto-ppp \
    libs/luci-lib-uqr \
    "

LUCI_VERSION = "${PV}-${@d.getVar('SRCREV')[:7]}"
LUCI_UCODEDIR = "${datadir}/ucode/luci"

EXTRA_OEMAKE = "FPIC=-fPIC LUCI_VERSION='${LUCI_VERSION}' LUCI_GITBRANCH='${LUCI_BRANCH}'"

do_compile() {
    # lemon generates the plural formula parser and runs on the build host;
    # build it first so the Makefile rule, which calls plain cc, is up to date
    ${BUILD_CC} ${BUILD_CFLAGS} -std=gnu17 ${BUILD_LDFLAGS} \
        -o ${S}/modules/luci-base/src/contrib/lemon ${S}/modules/luci-base/src/contrib/lemon.c
    oe_runmake -C ${S}/modules/luci-base/src compile
    oe_runmake -C ${S}/modules/luci-mod-status/src compile

    ${CC} ${CFLAGS} ${LDFLAGS} -fPIC -shared -o ${B}/html.so \
        ${S}/contrib/package/ucode-mod-html/src/html.c
    ${CC} ${CFLAGS} -std=gnu99 -I${STAGING_INCDIR}/libnl-tiny ${LDFLAGS} -fPIC -shared \
        -o ${B}/luci.so ${S}/libs/rpcd-mod-luci/src/luci.c -lubox -lubus -luci -lnl-tiny -ldl
    ${CC} ${CFLAGS} -std=gnu99 ${LDFLAGS} -fPIC -shared \
        -o ${B}/rrdns.so ${S}/libs/rpcd-mod-rrdns/src/rrdns.c -lubox -lubus
}

do_install() {
    for m in ${LUCI_MODULES}; do
        if [ -d ${S}/$m/htdocs ]; then
            install -d ${D}/www
            cp -R --no-preserve=ownership ${S}/$m/htdocs/. ${D}/www/
        fi
        if [ -d ${S}/$m/ucode ]; then
            install -d ${D}${LUCI_UCODEDIR}
            cp -R --no-preserve=ownership ${S}/$m/ucode/. ${D}${LUCI_UCODEDIR}/
        fi
        if [ -d ${S}/$m/root ]; then
            cp -R --no-preserve=ownership ${S}/$m/root/. ${D}/
        fi
    done
    rm -f ${D}${sysconfdir}/luci-uploads/.placeholder

    # Cache busting for the static resources, as luci.mk's SubstituteVersion
    find ${D}${LUCI_UCODEDIR} -type f -name '*.ut' -exec sed -i \
        -e 's/{# *\([^ ]*\)PKG_VERSION *#}/\1${LUCI_VERSION}/g' \
        -e 's/"\({{ *\(media\|resource\) *}}[^"]*\.\(js\|css\)\)"/"\1?v=${LUCI_VERSION}"/g' {} +

    oe_runmake -C ${S}/modules/luci-base/src install DESTDIR=${D}
    oe_runmake -C ${S}/modules/luci-mod-status/src install DESTDIR=${D}

    install -Dm 0755 ${B}/html.so ${D}${libdir}/ucode/html.so
    install -Dm 0755 ${B}/luci.so ${D}${libdir}/rpcd/luci.so
    install -Dm 0755 ${B}/rrdns.so ${D}${libdir}/rpcd/rrdns.so

    install -Dm 0755 ${UNPACKDIR}/luci-uhttpd.defaults ${D}${sysconfdir}/uci-defaults/30_luci-uhttpd
}

PACKAGES =+ "\
    ${PN}-light \
    ${@' '.join(m.split('/')[1] for m in d.getVar('LUCI_MODULES').split())} \
    ucode-mod-html \
    rpcd-mod-luci \
    rpcd-mod-rrdns \
    "

# The luci.mk install layout of each module decides what it packages
python populate_packages:prepend() {
    import os

    s = d.getVar('S')
    ucodedir = d.getVar('LUCI_UCODEDIR')
    for m in d.getVar('LUCI_MODULES').split():
        pkg = m.split('/')[1]
        files = (d.getVar('FILES:' + pkg) or '').split()
        for sub, dest in (('htdocs', '/www'), ('ucode', ucodedir), ('root', '')):
            top = os.path.join(s, m, sub)
            for root, dirs, names in os.walk(top):
                # os.walk lists directory symlinks in dirs
                links = [n for n in dirs if os.path.islink(os.path.join(root, n))]
                for name in names + links:
                    rel = os.path.relpath(os.path.join(root, name), top)
                    files.append(os.path.join(dest or '/', rel))
        d.setVar('FILES:' + pkg, ' '.join(files))
}

FILES:luci-base = "\
    ${libdir}/ucode/luci/core.so \
    ${LUCI_UCODEDIR}/version.uc \
    ${sysconfdir}/luci-uploads \
    ${sysconfdir}/uci-defaults/30_luci-uhttpd \
    "
FILES:luci-mod-status = "${bindir}/luci-bwc"
FILES:ucode-mod-html = "${libdir}/ucode/html.so"
FILES:rpcd-mod-luci = "${libdir}/rpcd/luci.so"
FILES:rpcd-mod-rrdns = "${libdir}/rpcd/rrdns.so"

CONFFILES:luci-base = "${sysconfdir}/config/luci"

LICENSE:luci-base = "Apache-2.0"
LICENSE:luci-mod-network = "Apache-2.0"
LICENSE:luci-mod-status = "Apache-2.0"
LICENSE:luci-mod-system = "Apache-2.0"
LICENSE:luci-theme-bootstrap = "Apache-2.0"
LICENSE:luci-app-firewall = "Apache-2.0"
LICENSE:luci-proto-ipv6 = "Apache-2.0"
LICENSE:luci-proto-ppp = "Apache-2.0"
LICENSE:luci-lib-uqr = "Apache-2.0"
LICENSE:ucode-mod-html = "ISC"
LICENSE:rpcd-mod-luci = "ISC"
LICENSE:rpcd-mod-rrdns = "ISC"

ALLOW_EMPTY:${PN} = "1"
ALLOW_EMPTY:${PN}-light = "1"

RDEPENDS:${PN} = "${PN}-light"
RDEPENDS:${PN}-light = "\
    luci-app-firewall \
    luci-mod-network \
    luci-mod-status \
    luci-mod-system \
    luci-proto-ppp \
    luci-theme-bootstrap \
    rpcd-mod-rrdns \
    uhttpd \
    ${@bb.utils.contains('DISTRO_FEATURES', 'ipv6', 'luci-proto-ipv6', '', d)} \
    "
RDEPENDS:luci-base = "\
    cgi-io \
    lucihttp \
    rpcd \
    rpcd-mod-luci \
    ucode \
    ucode-mod-html \
    uci \
    "
RDEPENDS:luci-mod-network = "luci-base luci-lib-uqr rpcd"
RDEPENDS:luci-mod-status = "luci-base iwinfo rpcd"
RDEPENDS:luci-mod-system = "luci-base"
RDEPENDS:luci-theme-bootstrap = "luci-base"
RDEPENDS:luci-app-firewall = "luci-base firewall3"
RDEPENDS:luci-proto-ipv6 = "luci-base"
RDEPENDS:luci-proto-ppp = "luci-base"
RDEPENDS:rpcd-mod-luci = "rpcd"
RDEPENDS:rpcd-mod-rrdns = "rpcd"
RDEPENDS:ucode-mod-html = "ucode"
