package drs.model;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for ResourceRequest (new feature 2
 * of DRS-Enhanced). Tests constructors, the workflow
 * status, and toString.
 */
public class ResourceRequestTest
{
    /**
     * Tests that the constructor correctly sets all
     * fields and that getters return them.
     */
    @Test
    void testConstructorAndGetters()
    {
        ResourceRequest request = new ResourceRequest(
            1001, ResourceType.DRINKING_WATER, 500,
            "dispatcher");

        assertEquals(1001, request.getReportId());
        assertEquals(ResourceType.DRINKING_WATER,
            request.getResourceType());
        assertEquals(500, request.getQuantity());
        assertEquals("dispatcher",
            request.getRequestedBy());
        assertEquals(RequestStatus.REQUESTED,
            request.getStatus());
        assertNotNull(request.getRequestedAt());
    } // end method testConstructorAndGetters

    /**
     * Tests that a new request always starts in the
     * REQUESTED status.
     */
    @Test
    void testInitialStatusIsRequested()
    {
        ResourceRequest request
            = new ResourceRequest();

        assertEquals(RequestStatus.REQUESTED,
            request.getStatus());
    } // end method testInitialStatusIsRequested

    /**
     * Tests the workflow from REQUESTED through
     * APPROVED to DELIVERED.
     */
    @Test
    void testStatusWorkflow()
    {
        ResourceRequest request = new ResourceRequest(
            1001, ResourceType.MEDICAL_SUPPLIES, 20,
            "coordinator");

        request.setStatus(RequestStatus.APPROVED);
        assertEquals(RequestStatus.APPROVED,
            request.getStatus());

        request.setStatus(RequestStatus.DELIVERED);
        assertEquals(RequestStatus.DELIVERED,
            request.getStatus());
    } // end method testStatusWorkflow

    /**
     * Tests that setters correctly update field
     * values.
     */
    @Test
    void testSetters()
    {
        ResourceRequest request
            = new ResourceRequest();

        request.setRequestId(12);
        request.setReportId(1002);
        request.setResourceType(
            ResourceType.POWER_GENERATORS);
        request.setQuantity(3);
        request.setRequestedBy("admin");

        assertEquals(12, request.getRequestId());
        assertEquals(1002, request.getReportId());
        assertEquals(ResourceType.POWER_GENERATORS,
            request.getResourceType());
        assertEquals(3, request.getQuantity());
        assertEquals("admin",
            request.getRequestedBy());
    } // end method testSetters

    /**
     * Tests that toString includes the request ID,
     * report ID, resource type, and status.
     */
    @Test
    void testToString()
    {
        ResourceRequest request = new ResourceRequest(
            1001, ResourceType.FOOD_SUPPLIES, 100,
            "public");
        request.setRequestId(5);

        String str = request.toString();

        assertTrue(str.contains("RQ-005"));
        assertTrue(str.contains("DR-1001"));
        assertTrue(str.contains("Food Supplies"));
        assertTrue(str.contains("Requested"));
    } // end method testToString

} // end class ResourceRequestTest
