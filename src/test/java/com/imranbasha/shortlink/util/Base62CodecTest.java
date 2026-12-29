package com.imranbasha.shortlink.util;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class Base62CodecTest {

    @Test
    void sameIdAlwaysProducesSameCode() {
        assertEquals(Base62Codec.encode(42), Base62Codec.encode(42));
    }

    @Test
    void differentIdsProduceDifferentCodes() {
        assertNotEquals(Base62Codec.encode(1), Base62Codec.encode(2));
        assertNotEquals(Base62Codec.encode(1000), Base62Codec.encode(1001));
    }

    @Test
    void codeUsesOnlyUrlSafeCharacters() {
        assertTrue(Base62Codec.encode(123456).matches("[0-9a-zA-Z]+"));
    }
}
