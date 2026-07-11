<?xml version="1.0" encoding="UTF-8"?>
<xsl:stylesheet version="1.0"
    xmlns:xsl="http://www.w3.org/1999/XSL/Transform"
    xmlns:checkstyle="http://checkstyle.sourceforge.net/saxon/checkstyle"
    exclude-result-prefixes="checkstyle">
    <xsl:output method="html" indent="yes" encoding="UTF-8"/>
    <xsl:template match="/">
        <html>
            <head>
                <title>Checkstyle Report</title>
                <style type="text/css">
                    body { font-family: Arial, sans-serif; margin: 2em; }
                    h1 { color: #333; }
                    table { border-collapse: collapse; width: 100%; }
                    th, td { border: 1px solid #ccc; padding: 6px 10px; text-align: left; }
                    th { background: #f0f0f0; }
                    .error { color: #c00; font-weight: bold; }
                    .warning { color: #c60; }
                    .info { color: #666; }
                </style>
            </head>
            <body>
                <h1>Checkstyle Report</h1>
                <p>Generated: <xsl:value-of select="/checkstyle-checker/@version"/></p>
                <table>
                    <tr>
                        <th>File</th>
                        <th>Line</th>
                        <th>Severity</th>
                        <th>Message</th>
                        <th>Source</th>
                    </tr>
                    <xsl:for-each select="//file/error">
                        <tr>
                            <td><xsl:value-of select="ancestor::file/@name"/></td>
                            <td><xsl:value-of select="@line"/></td>
                            <td>
                                <xsl:attribute name="class">
                                    <xsl:value-of select="@severity"/>
                                </xsl:attribute>
                                <xsl:value-of select="@severity"/>
                            </td>
                            <td><xsl:value-of select="@message"/></td>
                            <td><xsl:value-of select="@source"/></td>
                        </tr>
                    </xsl:for-each>
                </table>
            </body>
        </html>
    </xsl:template>
</xsl:stylesheet>
