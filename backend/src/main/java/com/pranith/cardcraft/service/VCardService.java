package com.pranith.cardcraft.service;

import com.pranith.cardcraft.model.Card;
import org.springframework.stereotype.Service;

/** Builds a vCard 3.0 file so a visitor can save the contact straight to their phone. */
@Service
public class VCardService {

    public String build(Card card) {
        StringBuilder sb = new StringBuilder();
        line(sb, "BEGIN:VCARD");
        line(sb, "VERSION:3.0");
        line(sb, "FN:" + escape(card.getFullName()));
        line(sb, "N:" + escape(card.getFullName()) + ";;;;");
        if (has(card.getCompany())) line(sb, "ORG:" + escape(card.getCompany()));
        if (has(card.getJobTitle())) line(sb, "TITLE:" + escape(card.getJobTitle()));
        if (has(card.getPhone())) line(sb, "TEL;TYPE=CELL:" + escape(card.getPhone()));
        if (has(card.getEmail())) line(sb, "EMAIL;TYPE=INTERNET:" + escape(card.getEmail()));
        if (has(card.getWebsite())) line(sb, "URL:" + escape(card.getWebsite()));
        if (has(card.getLocation())) line(sb, "ADR;TYPE=WORK:;;" + escape(card.getLocation()) + ";;;;");
        if (has(card.getBio())) line(sb, "NOTE:" + escape(card.getBio()));
        line(sb, "END:VCARD");
        return sb.toString();
    }

    private static boolean has(String value) {
        return value != null && !value.isBlank();
    }

    private static void line(StringBuilder sb, String text) {
        sb.append(text).append("\r\n");
    }

    /** Escapes the characters that have a special meaning in vCard values. */
    static String escape(String value) {
        return value
                .replace("\\", "\\\\")
                .replace(";", "\\;")
                .replace(",", "\\,")
                .replace("\r\n", "\\n")
                .replace("\n", "\\n")
                .replace("\r", "\\n");
    }
}
