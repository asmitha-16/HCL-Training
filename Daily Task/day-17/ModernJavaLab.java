import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * ModernJavaLab.java
 *
 * Day 17 Hands-on Lab: Java 9-21 Key Features, Immutable Collections & Modern APIs
 * -----------------------------------------------------------------------------
 * Shape & Invoice Lab:
 * 1. sealed interface Shape permits Circle, Rectangle, Triangle (records with
 *    compact constructors validating positive geometry constraints).
 * 2. Exhaustive pattern-matching switch for area, perimeter, and description.
 * 3. Pattern matching for instanceof (guarded square check).
 * 4. Invoice email template using Java Text Blocks ("""...""") + formatted().
 * 5. List.of() / Set.of() / Map.of() immutability (UnsupportedOperationException).
 * 6. Modern String methods: strip(), isBlank(), lines(), repeat().
 * 7. var guidelines (clear RHS inference vs avoiding ambiguous types).
 * -----------------------------------------------------------------------------
 */
public class ModernJavaLab {

    public sealed interface Shape permits Circle, Rectangle, Triangle {}

    public record Circle(double radius) implements Shape {
        public Circle {
            if (radius <= 0) {
                throw new IllegalArgumentException("Circle radius must be > 0, got: " + radius);
            }
        }
    }

    public record Rectangle(double width, double height) implements Shape {
        public Rectangle {
            if (width <= 0 || height <= 0) {
                throw new IllegalArgumentException("Rectangle dimensions must be > 0");
            }
        }
    }

    public record Triangle(double base, double height, double sideA, double sideB, double sideC) implements Shape {
        public Triangle {
            if (base <= 0 || height <= 0 || sideA <= 0 || sideB <= 0 || sideC <= 0) {
                throw new IllegalArgumentException("Triangle dimensions must all be > 0");
            }
            if (sideA + sideB <= sideC || sideA + sideC <= sideB || sideB + sideC <= sideA) {
                throw new IllegalArgumentException("Invalid triangle side lengths (violates triangle inequality)");
            }
        }
    }

    public static double calculateArea(Shape shape) {
        // Exhaustive pattern-matching switch over sealed Shape (no default branch needed)
        return switch (shape) {
            case Circle c -> Math.PI * c.radius() * c.radius();
            case Rectangle r -> r.width() * r.height();
            case Triangle t -> 0.5 * t.base() * t.height();
        };
    }

    public static double calculatePerimeter(Shape shape) {
        return switch (shape) {
            case Circle c -> 2.0 * Math.PI * c.radius();
            case Rectangle r -> 2.0 * (r.width() + r.height());
            case Triangle t -> t.sideA() + t.sideB() + t.sideC();
        };
    }

    public static String describeShape(Shape shape) {
        if (shape instanceof Rectangle r && Double.compare(r.width(), r.height()) == 0) {
            return String.format("Square(side=%.2f)", r.width());
        }
        return switch (shape) {
            case Circle c -> String.format("Circle(r=%.2f)", c.radius());
            case Rectangle r -> String.format("Rectangle(%.2f x %.2f)", r.width(), r.height());
            case Triangle t -> String.format("Triangle(base=%.2f, h=%.2f)", t.base(), t.height());
        };
    }

    public static String renderInvoiceEmail(
            String customerName,
            String invoiceId,
            LocalDate issueDate,
            String cleanedLineItems,
            double totalAmountInr) {
        var template = """
                Subject: Invoice %s — Campus Makerspace Geometry Fabrication
                ----------------------------------------------------------------
                Dear %s,

                Thank you for your order on %s. Here are your cleaned line items:

                %s

                Total Payable (incl. GST) : INR %.2f
                Payment Terms             : Net 7 Days (Campus Finance Portal)
                ----------------------------------------------------------------
                Regards,
                Campus Fabrication & Billing Desk
                """;
        return template.formatted(invoiceId, customerName, issueDate, cleanedLineItems, totalAmountInr);
    }

    public static String cleanUserNotes(String rawMultilineInput) {
        if (rawMultilineInput == null || rawMultilineInput.isBlank()) {
            return "  (No special instructions)";
        }
        return rawMultilineInput.lines()
                .map(String::strip)
                .filter(line -> !line.isBlank())
                .map(line -> "  * " + line)
                .collect(Collectors.joining("\n"));
    }

    public static void main(String[] args) {
        var banner = "=".repeat(79);
        System.out.println(banner);
        System.out.println("   DAY 17: MODERN JAVA (9-21) — SHAPE & INVOICE LAB");
        System.out.println(banner);

        // 1. Sealed Interface + Records + Exhaustive Pattern-Matching Switch
        // Good use of `var`: RHS clearly reveals List<Shape>
        var shapes = List.<Shape>of(
                new Circle(5.0),
                new Rectangle(4.0, 4.0),
                new Rectangle(6.0, 3.5),
                new Triangle(8.0, 5.0, 6.0, 7.0, 8.0)
        );

        System.out.println("\n[1] SEALED SHAPE & EXHAUSTIVE PATTERN-MATCHING SWITCH:");
        var totalArea = 0.0;
        for (var shape : shapes) {
            var area = calculateArea(shape);
            var perimeter = calculatePerimeter(shape);
            totalArea += area;
            System.out.printf("  - %-28s | Area: %7.2f | Perimeter: %7.2f%n",
                    describeShape(shape), area, perimeter);
        }
        System.out.printf("  => Combined Geometry Area: %.2f sq.units%n", totalArea);

        // Compact constructor validation check
        try {
            new Circle(-2.0);
        } catch (IllegalArgumentException e) {
            System.out.println("  - Record validation guard  : " + e.getMessage());
        }

        // 2. Modern String methods (strip, isBlank, lines, repeat) + Text Block Invoice
        var messyNotes = "\u2003  Acrylic laser cut — Circle (r=5)  \n   \n\t  Engrave Student ID on Square plate  \n  ";
        var cleanedNotes = cleanUserNotes(messyNotes);
        var invoiceEmail = renderInvoiceEmail(
                "  Asmitha B  ".strip(),
                "INV-2026-0417",
                LocalDate.of(2026, 12, 7),
                cleanedNotes,
                Math.round(totalArea * 12.5 * 100.0) / 100.0
        );

        System.out.println("\n[2] CLEANED INPUT (strip/isBlank/lines/repeat) + TEXT BLOCK INVOICE:");
        System.out.println(invoiceEmail);

        // 3. Immutable Collections (List.of, Set.of, Map.of) -> UnsupportedOperationException
        System.out.println("[3] IMMUTABLE COLLECTIONS (List.of / Set.of / Map.of):");
        var immutableList = List.of("CIRCLE", "RECTANGLE", "TRIANGLE");
        var immutableSet = Set.of("INR", "USD");
        var immutableMap = Map.of("GST", 0.18, "DISCOUNT", 0.05);

        verifyImmutable("List.of.add", () -> immutableList.add("HEXAGON"));
        verifyImmutable("Set.of.remove", () -> immutableSet.remove("INR"));
        verifyImmutable("Map.of.put", () -> immutableMap.put("TAX", 0.10));

        System.out.println(banner);
    }

    private static void verifyImmutable(String operation, Runnable mutator) {
        try {
            mutator.run();
            System.out.println("  - " + operation + " unexpectedly succeeded!");
        } catch (UnsupportedOperationException ex) {
            System.out.println("  - " + operation + " threw UnsupportedOperationException as expected.");
        }
    }
}
