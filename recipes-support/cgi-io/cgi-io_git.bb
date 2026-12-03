# Recipe created by recipetool
# This is the basis of a recipe and may need further editing in order to be fully functional.
# (Feel free to remove these comments when editing.)

# Unable to find any files that looked like license statements. Check the accompanying
# documentation and source headers and set LICENSE and LIC_FILES_CHKSUM accordingly.
#
# NOTE: LICENSE is being set to "CLOSED" to allow you to at least start building - if
# this is not accurate with respect to the licensing of the software being built (it
# will not be in most cases) you must specify the correct value before using this
# recipe for anything other than initial testing/development!
LICENSE = "ISC AND MIT"
LIC_FILES_CHKSUM = "file://main.c;beginline=1;endline=17;md5=5575bf2208fe08f4718ab46b4dc602d7 \
                    file://multipart_parser.c;beginline=1;endline=4;md5=5300a1f2ef0420d64635f8e81858c30f"

SRC_URI = "git://git.openwrt.org/project/cgi-io.git;protocol=https;branch=master"

# Modify these as desired
PV = "1.0+git"
SRCREV = "31cb3c89f02d918d7f17bf62a80c852fc38a1ca1"
PROVIDES = "cgi-io"
DEPENDS = "libubox ubus"
RDEPENDS:${PN} = "libubox ubus"

inherit cmake python3native

do_install:append() {
	install -dm 0755 ${D}/www/cgi-bin
	ln -s /usr/sbin/cgi-io ${D}/www/cgi-bin/cgi-upload
	ln -s /usr/sbin/cgi-io ${D}/www/cgi-bin/cgi-download
	ln -s /usr/sbin/cgi-io ${D}/www/cgi-bin/cgi-backup
	ln -s /usr/sbin/cgi-io ${D}/www/cgi-bin/cgi-exec
}

FILES:${PN}  += "/www/cgi-bin/*"

# Specify any options you want to pass to cmake using EXTRA_OECMAKE:
EXTRA_OECMAKE = ""

