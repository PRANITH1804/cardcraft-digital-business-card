package com.pranith.cardcraft.service;

import com.pranith.cardcraft.model.Card;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class VCardServiceTest {

    private final VCardService service = new VCardService();

    @Test
    void escapesSpecialCharacters() {
        assertEquals("a\\;b\\,c\\\\d\\ne", VCardService.escape("a;b,c\\d\ne"));
    }

    @Test
    void buildsVCardWithOnlyTheFieldsThatAreSet() {
        Card card = new Card();
        card.setFullName("Asha Menon");
        card.setCompany("Example, Inc.");
        card.setEmail("asha@example.com");

        String vcard = service.build(card);

        assertTrue(vcard.startsWith("BEGIN:VCARD\r\nVERSION:3.0\r\n"));
        assertTrue(vcard.contains("FN:Asha Menon\r\n"));
        assertTrue(vcard.contains("ORG:Example\\, Inc.\r\n"));
        assertTrue(vcard.contains("EMAIL;TYPE=INTERNET:asha@example.com\r\n"));
        assertFalse(vcard.contains("TEL"), "no phone was set");
        assertTrue(vcard.endsWith("END:VCARD\r\n"));
    }
}
