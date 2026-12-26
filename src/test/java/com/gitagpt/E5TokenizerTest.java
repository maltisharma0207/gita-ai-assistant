
package com.gitagpt;

import com.gitagpt.service.E5Tokenizer;
import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class E5TokenizerTest {

    private final E5Tokenizer tokenizer = new E5Tokenizer(
            "models/e5-small/onnx/tokenizer.json"
    );

    E5TokenizerTest() throws IOException {
    }

    @Test
    void shouldTokenizeEnglish() {
        var result = tokenizer.tokenizeQuery(
                "What is the meaning of Dharma?"
        );

        assertTrue(result.length() > 0);
        assertEquals(result.inputIds().length, result.attentionMask().length);

        System.out.println("ENGLISH TOKENS:");
        System.out.println(String.join(" ", result.tokens()));
        System.out.println("Token count: " + result.length());
    }

    @Test
    void shouldTokenizeHindi() {
        var result = tokenizer.tokenizeQuery("धर्म क्या है?");

        assertTrue(result.length() > 0);

        System.out.println("HINDI TOKENS:");
        System.out.println(String.join(" ", result.tokens()));
        System.out.println("Token count: " + result.length());
    }

    @Test
    void shouldTokenizeSanskrit() {
        var result = tokenizer.tokenizePassage(
                "कर्मण्येवाधिकारस्ते मा फलेषु कदाचन"
        );

        assertTrue(result.length() > 0);

        System.out.println("SANSKRIT TOKENS:");
        System.out.println(String.join(" ", result.tokens()));
        System.out.println("Token count: " + result.length());
    }
}
