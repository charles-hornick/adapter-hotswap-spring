package be.charleshornick.hotswap.adapter;

/**
 * Port (driven side) — the contract for fetching an animal name.
 * Adapters implement this to call different upstream services.
 */
public interface AnimalPort {

    String getAnimal();

    String name();
}
