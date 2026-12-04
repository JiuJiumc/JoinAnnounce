package com.example.joinannounce;

import java.nio.file.*;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import static org.junit.jupiter.api.Assertions.*;

class AgreementSettingsTest {
    @TempDir Path temp;
    private Path config(String replacement,String value) throws Exception {
        String source=Files.readString(Path.of("src/main/resources/agreement.yml"));
        Path target=temp.resolve("agreement.yml");
        Files.writeString(target,source.replace(replacement,value));return target;
    }
    @Test void shippedTextPreservesAllSectionsAndFiveMinuteTimeout() throws Exception {
        var c=AgreementSettings.load(config("enabled: false","enabled: true").toFile());
        assertTrue(c.enabled());assertTrue(c.remember());assertEquals(300,c.timeout());
        assertEquals(5,c.content().stream().filter(l->l.contains(" ｜ ")).count());
        assertTrue(c.content().stream().anyMatch(l->l.contains("不赞助也没关系")));
        assertTrue(c.agree().contains("同意并进入"));assertTrue(c.reject().contains("退出连接"));
    }
    @Test void rejectInvalidTimeoutAndRevision() throws Exception {
        assertThrows(IllegalArgumentException.class,()->AgreementSettings.load(config("timeout: 300","timeout: 0").toFile()));
        assertThrows(IllegalArgumentException.class,()->AgreementSettings.load(config("revision: '1'","revision: '../invalid'").toFile()));
    }
    @Test void typoDoesNotSilentlyDisableAgreement() throws Exception {
        assertThrows(IllegalArgumentException.class,()->AgreementSettings.load(config("enabled: false","enabled: misspelled").toFile()));
    }
}
