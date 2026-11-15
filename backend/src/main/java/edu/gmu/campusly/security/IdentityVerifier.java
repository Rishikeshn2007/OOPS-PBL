package edu.gmu.campusly.security;
/** Abstraction allows real Firebase verification in production and controlled identities in tests. */
public interface IdentityVerifier {
 VerifiedIdentity verify(String token);
 record VerifiedIdentity(String uid, String email, String name) {}
}

