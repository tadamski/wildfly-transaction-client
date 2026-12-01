/*
 * JBoss, Home of Professional Open Source.
 * Copyright 2022 Red Hat, Inc., and individual contributors
 * as indicated by the @author tags.
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package org.wildfly.transaction.client;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.net.URI;
import java.util.Base64;

import org.junit.Test;

/**
 * The route hint stored with a subordinate resource must survive serialization, and a resource that was stored
 * before the hint existed must still be readable.
 */
public class SerializedXAResourceRouteHintTestCase {

    private static final URI LOCATION = URI.create("https://svc.example:8443/wildfly-services");

    /** A {@code SerializedXAResource(location, parentName)} written by the version without the hint. */
    private static final String STORED_WITHOUT_HINT = "rO0ABXNyADNvcmcud2lsZGZseS50cmFuc2FjdGlvbi5jbGllbnQuU2VyaWFsaXplZFhBUmVzb3VyY2X4AlXBLME0zwIAAkwACGxvY2F0aW9udAAOTGphdmEvbmV0L1VSSTtMAApwYXJlbnROYW1ldAASTGphdmEvbGFuZy9TdHJpbmc7eHBzcgAMamF2YS5uZXQuVVJJrAF4LkOeSasDAAFMAAZzdHJpbmdxAH4AAnhwdAApaHR0cHM6Ly9zdmMuZXhhbXBsZTo4NDQzL3dpbGRmbHktc2VydmljZXN4dAAHY29vcmQtMA==";

    @Test
    public void testHintIsStoredAndRestored() throws Exception {
        final Object restored = roundTrip(new SerializedXAResource(LOCATION, "coord-0", "svc-1"));
        assertTrue(restored instanceof SubordinateXAResource);
        assertEquals("svc-1", ((SubordinateXAResource) restored).getRouteHint());
    }

    @Test
    public void testResourceStoredWithoutHintIsStillRead() throws Exception {
        final byte[] stored = Base64.getDecoder().decode(STORED_WITHOUT_HINT);
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(stored))) {
            final Object restored = in.readObject();
            assertTrue(restored instanceof SubordinateXAResource);
            assertNull(((SubordinateXAResource) restored).getRouteHint());
        }
    }

    private static Object roundTrip(final Object object) throws Exception {
        final ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        try (ObjectOutputStream out = new ObjectOutputStream(bytes)) {
            out.writeObject(object);
        }
        try (ObjectInputStream in = new ObjectInputStream(new ByteArrayInputStream(bytes.toByteArray()))) {
            return in.readObject();
        }
    }
}
