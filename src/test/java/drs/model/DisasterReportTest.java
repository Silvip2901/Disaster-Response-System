package drs.model;

import org.junit.jupiter.api.BeforeEach; 
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

/**
 * JUnit test class for DisasterReport. Tests
 * constructors, getters, setters, priority
 * calculation, department management, status
 * transitions, and toString formatting.
 */
public class DisasterReportTest
{
    /**
     * Resets the ID counter before each test to
     * ensure predictable report IDs.
     */
    @BeforeEach
    void setUp()
    {
        DisasterReport.resetIdCounter(1001);
    } // end method setUp

    /**
     * Tests that the default constructor generates
     * an auto-incrementing ID and sets the initial
     * status to SUBMITTED.
     */
    @Test
    void testDefaultConstructor()
    {
        DisasterReport report = new DisasterReport();

        assertEquals(1001, report.getReportId());
        assertEquals(ReportStatus.SUBMITTED,
            report.getStatus());
        assertNotNull(report.getReportedDateTime());
        assertNotNull(
            report.getAssignedDepartments());
        assertTrue(
            report.getAssignedDepartments().isEmpty());
    } // end method testDefaultConstructor

    /**
     * Tests that the parameterised constructor
     * correctly sets all fields.
     */
    @Test
    void testParameterisedConstructor()
    {
        Location loc = new Location(
            "123 Main St", "Miami", "FL",
            "33101", 25.76, -80.19);

        DisasterReport report = new DisasterReport(
            "John", "555-1234", "john@test.com",
            DisasterType.HURRICANE,
            SeverityLevel.CRITICAL, loc,
            "Major hurricane", 5000, true, true);

        assertEquals("John",
            report.getReporterName());
        assertEquals("555-1234",
            report.getReporterPhone());
        assertEquals("john@test.com",
            report.getReporterEmail());
        assertEquals(DisasterType.HURRICANE,
            report.getDisasterType());
        assertEquals(SeverityLevel.CRITICAL,
            report.getSeverityLevel());
        assertEquals("Miami",
            report.getLocation().getCity());
        assertEquals("Major hurricane",
            report.getDescription());
        assertEquals(5000,
            report.getEstimatedAffectedPeople());
        assertTrue(report.isInjuriesReported());
        assertTrue(report.isInfrastructureDamage());
    } // end method testParameterisedConstructor

    /**
     * Tests that consecutive reports receive
     * sequential IDs.
     */
    @Test
    void testAutoIncrementingId()
    {
        DisasterReport r1 = new DisasterReport();
        DisasterReport r2 = new DisasterReport();

        assertEquals(
            r1.getReportId() + 1,
            r2.getReportId());
    } // end method testAutoIncrementingId

    /**
     * Tests that setting severity updates the
     * lastUpdated timestamp.
     */
    @Test
    void testSettersUpdateLastUpdated()
    {
        DisasterReport report = new DisasterReport();
        report.setSeverityLevel(SeverityLevel.HIGH);

        assertNotNull(report.getLastUpdated());
    } // end method testSettersUpdateLastUpdated

    /**
     * Tests priority score for a critical report
     * with injuries, infrastructure damage, and
     * over 1000 affected people.
     * Expected: 1*10 -5 -3 -5 = -3 -> max(1,-3) = 1
     */
    @Test
    void testPriorityScoreCriticalWithInjuries()
    {
        Location loc = new Location(
            "", "City", "", "", 0, 0);

        DisasterReport report = new DisasterReport(
            "A", "", "", DisasterType.FIRE,
            SeverityLevel.CRITICAL, loc, "desc",
            5000, true, true);

        assertEquals(1,
            report.calculatePriorityScore());
    } // end method testPriorityScoreCriticalWithInjuries

    /**
     * Tests priority score for a low severity report
     * with no impact factors.
     * Expected: 4*10 = 40
     */
    @Test
    void testPriorityScoreLowNoImpact()
    {
        Location loc = new Location(
            "", "City", "", "", 0, 0);

        DisasterReport report = new DisasterReport(
            "A", "", "", DisasterType.FIRE,
            SeverityLevel.LOW, loc, "desc",
            5, false, false);

        assertEquals(40,
            report.calculatePriorityScore());
    } // end method testPriorityScoreLowNoImpact

    /**
     * Tests priority score for a medium severity
     * report with injuries and 150 affected.
     * Expected: 3*10 -5 -3 = 22
     */
    @Test
    void testPriorityScoreMediumModerateImpact()
    {
        Location loc = new Location(
            "", "City", "", "", 0, 0);

        DisasterReport report = new DisasterReport(
            "A", "", "", DisasterType.FLOOD,
            SeverityLevel.MEDIUM, loc, "desc",
            150, true, false);

        assertEquals(22,
            report.calculatePriorityScore());
    } // end method testPriorityScoreMediumModerateImpact

    /**
     * Tests that adding the same department twice
     * does not create a duplicate entry.
     */
    @Test
    void testAddDepartmentPreventsDuplicates()
    {
        DisasterReport report = new DisasterReport();

        report.addDepartment(
            DepartmentType.FIRE_AND_EMERGENCY);
        report.addDepartment(
            DepartmentType.FIRE_AND_EMERGENCY);

        assertEquals(1,
            report.getAssignedDepartments().size());
    } // end method testAddDepartmentPreventsDuplicates

    /**
     * Tests that a department can be removed after
     * being added.
     */
    @Test
    void testRemoveDepartment()
    {
        DisasterReport report = new DisasterReport();

        report.addDepartment(DepartmentType.HOSPITAL);
        report.removeDepartment(
            DepartmentType.HOSPITAL);

        assertTrue(
            report.getAssignedDepartments().isEmpty());
    } // end method testRemoveDepartment

    /**
     * Tests that report status can be transitioned
     * through the lifecycle.
     */
    @Test
    void testStatusTransition()
    {
        DisasterReport report = new DisasterReport();

        assertEquals(ReportStatus.SUBMITTED,
            report.getStatus());

        report.setStatus(ReportStatus.UNDER_REVIEW);
        assertEquals(ReportStatus.UNDER_REVIEW,
            report.getStatus());

        report.setStatus(ReportStatus.RESOLVED);
        assertEquals(ReportStatus.RESOLVED,
            report.getStatus());
    } // end method testStatusTransition

    /**
     * Tests that toString contains the expected
     * report identifiers and field values.
     */
    @Test
    void testToStringFormat()
    {
        Location loc = new Location(
            "", "Miami", "FL", "", 0, 0);

        DisasterReport report = new DisasterReport(
            "John", "", "", DisasterType.HURRICANE,
            SeverityLevel.CRITICAL, loc, "test",
            100, false, false);

        String str = report.toString();

        assertTrue(str.contains("DR-"));
        assertTrue(str.contains("Hurricane"));
        assertTrue(str.contains("Critical"));
        assertTrue(str.contains("Miami"));
    } // end method testToStringFormat

    /**
     * Tests that getFormattedDateTime returns a
     * string matching the expected date-time pattern.
     */
    @Test
    void testFormattedDateTime()
    {
        DisasterReport report = new DisasterReport();
        String formatted
            = report.getFormattedDateTime();

        assertNotNull(formatted);
        assertTrue(formatted.matches(
            "\\d{4}-\\d{2}-\\d{2}"
                + " \\d{2}:\\d{2}:\\d{2}"));
    } // end method testFormattedDateTime

} // end class DisasterReportTest