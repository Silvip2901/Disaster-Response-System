package drs.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for Shelter (new feature 1 of
 * DRS-Enhanced). Tests constructors, occupancy rules,
 * automatic status changes, and toString.
 */
public class ShelterTest
{
    /**
     * Tests that the constructor correctly sets all
     * fields and that getters return them.
     */
    @Test
    void testConstructorAndGetters()
    {
        Shelter shelter = new Shelter(
            "City Hall", "1 Main St", "Miami", 300);

        assertEquals("City Hall",
            shelter.getShelterName());
        assertEquals("1 Main St",
            shelter.getAddress());
        assertEquals("Miami", shelter.getCity());
        assertEquals(300, shelter.getCapacity());
        assertEquals(0,
            shelter.getCurrentOccupancy());
        assertEquals(ShelterStatus.OPEN,
            shelter.getStatus());
    } // end method testConstructorAndGetters

    /**
     * Tests that available space is the capacity
     * minus the current occupancy.
     */
    @Test
    void testAvailableSpace()
    {
        Shelter shelter = new Shelter(
            "S", "A", "C", 100);
        shelter.setCurrentOccupancy(40);

        assertEquals(60,
            shelter.getAvailableSpace());
    } // end method testAvailableSpace

    /**
     * Tests that occupancy cannot exceed capacity.
     */
    @Test
    void testOccupancyClampedToCapacity()
    {
        Shelter shelter = new Shelter(
            "S", "A", "C", 100);
        shelter.setCurrentOccupancy(250);

        assertEquals(100,
            shelter.getCurrentOccupancy());
        assertEquals(0,
            shelter.getAvailableSpace());
    } // end method testOccupancyClampedToCapacity

    /**
     * Tests that occupancy cannot go below zero.
     */
    @Test
    void testOccupancyClampedToZero()
    {
        Shelter shelter = new Shelter(
            "S", "A", "C", 100);
        shelter.setCurrentOccupancy(-10);

        assertEquals(0,
            shelter.getCurrentOccupancy());
    } // end method testOccupancyClampedToZero

    /**
     * Tests that the status moves to FULL when
     * capacity is reached and back to OPEN when
     * space becomes available.
     */
    @Test
    void testStatusChangesWithOccupancy()
    {
        Shelter shelter = new Shelter(
            "S", "A", "C", 50);

        shelter.setCurrentOccupancy(50);
        assertEquals(ShelterStatus.FULL,
            shelter.getStatus());

        shelter.setCurrentOccupancy(30);
        assertEquals(ShelterStatus.OPEN,
            shelter.getStatus());
    } // end method testStatusChangesWithOccupancy

    /**
     * Tests that a closed shelter stays closed when
     * the occupancy changes.
     */
    @Test
    void testClosedShelterStaysClosed()
    {
        Shelter shelter = new Shelter(
            "S", "A", "C", 50);
        shelter.setStatus(ShelterStatus.CLOSED);

        shelter.setCurrentOccupancy(10);

        assertEquals(ShelterStatus.CLOSED,
            shelter.getStatus());
    } // end method testClosedShelterStaysClosed

    /**
     * Tests that toString includes the shelter name,
     * city, and status display name.
     */
    @Test
    void testToString()
    {
        Shelter shelter = new Shelter(
            "Community Hall", "A", "Houston", 200);
        shelter.setShelterId(7);

        String str = shelter.toString();

        assertTrue(str.contains("SH-007"));
        assertTrue(str.contains("Community Hall"));
        assertTrue(str.contains("Houston"));
        assertTrue(str.contains("Open"));
    } // end method testToString

} // end class ShelterTest
