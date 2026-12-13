package com.enginertugrul.implant_tracker.util;

import com.mysql.cj.conf.HostInfo;
import com.mysql.cj.exceptions.CJException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.*;


class DatabaseBackupUtilTest {

    @Test
    @DisplayName("Should read the host, the port and the database name")
    void shouldReadHostPortAndDatabase() {
        assertAddress("jdbc:mysql://192.168.1.10:3307/implant_tracker", "192.168.1.10", 3307, "implant_tracker");
    }


    @Test
    @DisplayName("Should use the default MySQL port if the URL has no port")
    void shouldUseDefaultPort() {
        assertAddress("jdbc:mysql://localhost/implant_tracker", "localhost", 3306, "implant_tracker");
    }


    @Test
    @DisplayName("Should leave connection parameters out of the database name")
    void shouldIgnoreParameters() {
        assertAddress("jdbc:mysql://localhost:3306/implant_tracker?sslMode=REQUIRED&connectionTimeZone=Europe/Istanbul",
                "localhost", 3306, "implant_tracker");
    }


    @Test
    @DisplayName("Should accept a host name with an underscore")
    void shouldAcceptUnderscoreInHostName() {
        assertAddress("jdbc:mysql://clinic_pc:3306/implant_tracker", "clinic_pc", 3306, "implant_tracker");
    }


    @Test
    @DisplayName("Should reject a URL that is not a MySQL URL")
    void shouldRejectOtherDatabases() {
        assertThatExceptionOfType(CJException.class)
                .isThrownBy(() -> DatabaseBackupUtil.parseUrl("jdbc:postgresql://localhost:5432/implant_tracker"));
    }


    private static void assertAddress(String jdbcUrl, String host, int port, String database) {
        HostInfo address = DatabaseBackupUtil.parseUrl(jdbcUrl);

        assertThat(address.getHost()).isEqualTo(host);
        assertThat(address.getPort()).isEqualTo(port);
        assertThat(address.getDatabase()).isEqualTo(database);
    }
}