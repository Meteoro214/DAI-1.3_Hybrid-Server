<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
                xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
                xmlns:l="http://www.esei.uvigo.es/dai/hybridserver">
    <xsl:output method="html" indent="yes" encoding="utf-8"/>
    <xsl:template match="/">
        <xsl:text disable-output-escaping="yes">&lt;!DOCTYPE HTML&gt;</xsl:text>
        <html>
            <head>
                <title>Configuración</title>
            </head>
            <body>
                <h1>Configuración</h1>
                <xsl:apply-templates select="l:configuration/l:connections"/>
                <xsl:apply-templates select="l:configuration/l:database"/>
                <xsl:apply-templates select="l:configuration/l:servers"/>
            </body>
        </html>
    </xsl:template>

    <xsl:template match="l:connections">
        <div>
            <h3>Connections</h3>
            <table>
                <tr>
                    <th>http</th>
                    <th>webservice</th>
                    <th>numClients</th>
                </tr>
                    <tr>
                        <td>
                            <xsl:value-of select="l:http"/>
                        </td>
                        <td>
                            <xsl:value-of select="l:webservice"/>
                        </td>
                        <td>
                            <xsl:value-of select="l:numClients"/>
                        </td>
                    </tr>
            </table>
        </div>
    </xsl:template>

    <xsl:template match="l:database">
        <div>
            <h3>Database</h3>
            <table>
                <tr>
                    <th>user</th>
                    <th>password</th>
                    <th>url</th>
                </tr>
                    <tr>
                        <td>
                            <xsl:value-of select="l:user"/>
                        </td>
                        <td>
                            <xsl:value-of select="l:password"/>
                        </td>
                        <td>
                            <xsl:value-of select="l:url"/>
                        </td>
                    </tr>
            </table>
        </div>

    </xsl:template>

    <xsl:template match="l:servers">
        <div>
            <h3>Servers</h3>
            <table>
                <tr>
                    <th>name</th>
                    <th>wsdl</th>
                    <th>namespace</th>
                    <th>service</th>
                    <th>httpAddress</th>
                </tr>
                <xsl:apply-templates select="l:server"/>
            </table>
        </div>
    </xsl:template>

    <xsl:template match="l:server">
        <tr>
            <td>
                <xsl:value-of select="@name"/>
            </td>
            <td>
                <xsl:value-of select="@wsdl"/>
            </td>
            <td>
                <xsl:value-of select="@namespace"/>
            </td>
            <td>
                <xsl:value-of select="@service"/>
            </td>
            <td>
                <xsl:value-of select="@httpAddress"/>
            </td>
        </tr>
    </xsl:template>

</xsl:stylesheet>