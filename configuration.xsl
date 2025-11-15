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
                <div>
                    <h3>Connections</h3>
                    <table>
                        <tr>
                            <th>http</th>
                            <th>webservice</th>
                            <th>numClients</th>
                        </tr>
                        <xsl:apply-templates select="l:connections/l:connection"/>
                        <xsl:template match="l:connection">
                            <tr>
                                <td>
                                    <xsl:value-of select="@http"/>
                                </td>
                                <td>
                                    <xsl:value-of select="@webservice"/>
                                </td>
                                <td>
                                    <xsl:value-of select="@numClients"/>
                                </td>
                            </tr>
                        </xsl:template>
                    </table>
                </div>
                <div>
                    <h3>Database</h3>
                    <table>
                        <tr>
                            <th>user</th>
                            <th>password</th>
                            <th>url</th>
                        </tr>
                        <xsl:template match="l:databases">
                            <tr>
                                <td>
                                    <xsl:value-of select="@user"/>
                                </td>
                                <td>
                                    <xsl:value-of select="@password"/>
                                </td>
                                <td>
                                    <xsl:value-of select="@url"/>
                                </td>
                            </tr>
                        </xsl:template>
                    </table>
                </div>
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
                        <xsl:apply-templates select="l:servers/l:server"/>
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
                    </table>
                </div>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>