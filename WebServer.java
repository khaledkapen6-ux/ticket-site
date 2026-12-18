package web;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpServer;
import discount.*;
import exception.*;
import java.io.*;
import java.net.InetSocketAddress;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import model.*;
import notification.*;
import payment.*;
import refund.*;
import repository.*;
import service.BookingService;

/** Thin HTTP layer over the OOP model. All business rules stay in the model/service classes. */
public class WebServer {
    private final EventCatalog catalog = new EventCatalog();
    private final BookingRepository repository = new InMemoryBookingRepository();
    private final LoggingNotification notifier = new LoggingNotification(new EmailNotification());
    private final BookingService service = new BookingService(repository, new FullRefundPolicy(), notifier);
    private final Map<String, Payable> usedPayments = new HashMap<String, Payable>();

    public WebServer() {
        catalog.addEvent(new Concert("CNC-01", "Summer Night Concert", 400.00, "Artist X", 100.00));
        catalog.addEvent(new Conference("CNF-01", "Tech Future Conference", 600.00, 3, 75.00));
        catalog.addEvent(new SportsMatch("SPT-01", "Derby Match", 250.00, "Al Ahly", "Zamalek", 50.00));
    }

    public static void main(String[] args) throws IOException {
        int port = 8080;
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        final WebServer app = new WebServer();
        server.createContext("/", new com.sun.net.httpserver.HttpHandler() {
            @Override
            public void handle(HttpExchange ex) throws IOException {
                app.handle(ex);
            }
        });
        server.start();
        System.out.println("Ticket site running: http://localhost:" + port);
    }

    private synchronized void handle(HttpExchange ex) throws IOException {
        String path = ex.getRequestURI().getPath();
        String method = ex.getRequestMethod();
        try {
            if (path.startsWith("/api/")) {
                Map<String, String> p = parse(ex);
                String json;
                try {
                    json = route(method, path, p);
                } catch (IllegalArgumentException e) {
                    send(ex, 400, "application/json", "{\"error\":" + q(e.getMessage()) + "}"); return;
                } catch (IllegalStateException e) {
                    send(ex, 400, "application/json", "{\"error\":" + q(e.getMessage()) + "}"); return;
                } catch (BookingNotFoundException e) {
                    send(ex, 404, "application/json", "{\"error\":" + q(e.getMessage()) + "}"); return;
                } catch (PaymentFailedException e) {
                    send(ex, 402, "application/json", "{\"error\":" + q(e.getMessage()) + "}"); return;
                }
                send(ex, 200, "application/json", json);
            } else if (path.equals("/") || path.equals("/index.html")) {
                byte[] html = Files.readAllBytes(Paths.get("public", "index.html"));
                ex.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
                ex.sendResponseHeaders(200, html.length);
                ex.getResponseBody().write(html);
                ex.close();
            } else {
                send(ex, 404, "text/plain", "Not found");
            }
        } catch (Exception e) {
            e.printStackTrace();
            send(ex, 500, "application/json", "{\"error\":\"Server error\"}");
        }
    }

    private String route(String method, String path, Map<String, String> p) throws PaymentFailedException {
        if (method.equals("GET") && path.equals("/api/events")) {
            StringBuilder sb = new StringBuilder("[");
            for (Event e : catalog.getAllEvents()) {
                if (sb.length() > 1) sb.append(',');
                sb.append(eventJson(e));
            }
            return sb.append(']').toString();
        }
        if (method.equals("GET") && path.equals("/api/bookings")) {
            StringBuilder sb = new StringBuilder("[");
            for (Booking b : repository.findAll()) {
                if (sb.length() > 1) sb.append(',');
                sb.append(bookingJson(b));
            }
            return sb.append(']').toString();
        }
        if (method.equals("GET") && path.equals("/api/notifications")) {
            StringBuilder sb = new StringBuilder("[");
            for (String m : notifier.getLog()) {
                if (sb.length() > 1) sb.append(',');
                sb.append(q(m));
            }
            return sb.append(']').toString();
        }
        if (!method.equals("POST")) throw new IllegalArgumentException("Unsupported request.");

        if (path.equals("/api/settings")) {
            service.setRefundPolicy("half".equals(p.get("refund")) ? new HalfRefundPolicy() : new FullRefundPolicy());
            notifier.setDelegate("sms".equals(p.get("channel")) ? new SmsNotification() : new EmailNotification());
            return "{\"ok\":true}";
        }
        if (path.equals("/api/bookings")) {
            Customer c = new Customer(p.get("name"), p.get("email"), p.get("phone"));
            return bookingJson(service.createBooking(c));
        }
        // /api/bookings/{id}/{action}
        String[] parts = path.split("/");
        if (parts.length == 5 && parts[2].equals("bookings")) {
            String id = parts[3];
            String action = parts[4];
            if (action.equals("items")) {
                Event ev = catalog.findByCode(p.get("eventCode"));
                if (ev == null) throw new IllegalArgumentException("Event not found.");
                service.addItem(id, ev, num(p.get("quantity"), "Quantity"));
            } else if (action.equals("discount")) {
                service.applyDiscount(id, buildDiscount(p.get("type"), p.get("value")));
            } else if (action.equals("checkout")) {
                Payable payment = buildPayment(p);
                service.checkout(id, payment);
                usedPayments.put(id, payment);
            } else if (action.equals("cancel")) {
                Payable used = usedPayments.get(id);
                if (!(used instanceof Refundable)) {
                    throw new IllegalStateException("This payment method (cash) cannot be refunded.");
                }
                service.cancel(id, (Refundable) used);
            } else {
                throw new IllegalArgumentException("Unknown action.");
            }
            return bookingJson(repository.findById(id));
        }
        throw new IllegalArgumentException("Unknown request.");
    }

    // ---- factories: map form input to the right polymorphic implementation ----
    private DiscountStrategy buildDiscount(String type, String value) {
        if ("percent".equals(type)) return new PercentageDiscount(dbl(value, "Discount"));
        if ("fixed".equals(type)) return new FixedAmountDiscount(dbl(value, "Discount"));
        return new NoDiscount();
    }

    private Payable buildPayment(Map<String, String> p) {
        String m = p.get("method");
        if ("card".equals(m)) return new CreditCardPayment(p.get("cardNumber"), p.get("holder"));
        if ("wallet".equals(m)) return new WalletPayment(dbl(p.get("balance"), "Wallet balance"));
        if ("cash".equals(m)) return new CashPayment();
        throw new IllegalArgumentException("Choose a payment method.");
    }

    // ---- JSON helpers ----
    private String eventJson(Event e) {
        String type = e.getClass().getSimpleName();
        String detail = "";
        if (e instanceof Concert) detail = ((Concert) e).getArtist();
        else if (e instanceof Conference) detail = ((Conference) e).getDays() + " days";
        else if (e instanceof SportsMatch) detail = ((SportsMatch) e).getHomeTeam() + " vs " + ((SportsMatch) e).getAwayTeam();
        return "{\"code\":" + q(e.getEventCode()) + ",\"title\":" + q(e.getTitle()) + ",\"type\":" + q(type)
                + ",\"detail\":" + q(detail) + ",\"price\":" + m(e.calculateTicketPrice()) + "}";
    }

    private String bookingJson(Booking b) {
        StringBuilder items = new StringBuilder("[");
        for (BookingItem i : b.getItems()) {
            if (items.length() > 1) items.append(',');
            items.append("{\"title\":").append(q(i.getEvent().getTitle())).append(",\"quantity\":").append(i.getQuantity())
                 .append(",\"subtotal\":").append(m(i.getSubtotal())).append('}');
        }
        items.append(']');
        return "{\"id\":" + q(b.getBookingId()) + ",\"customer\":" + q(b.getCustomer().getName())
                + ",\"items\":" + items + ",\"original\":" + m(b.calculateOriginalTotal())
                + ",\"total\":" + m(b.calculateTotalAfterDiscount()) + ",\"paid\":" + b.isPaid()
                + ",\"cancelled\":" + b.isCancelled() + ",\"amountPaid\":" + m(b.getAmountPaid()) + "}";
    }

    private static String m(double d) { return String.format(Locale.US, "%.2f", d); }

    private static String q(String s) {
        if (s == null) return "null";
        StringBuilder sb = new StringBuilder("\"");
        for (char c : s.toCharArray()) {
            if (c == '"' || c == '\\') sb.append('\\').append(c);
            else if (c == '\n') sb.append("\\n");
            else if (c < 0x20) sb.append(' ');
            else sb.append(c);
        }
        return sb.append('"').toString();
    }

    private static int num(String s, String label) {
        try { return Integer.parseInt(s.trim()); }
        catch (Exception e) { throw new IllegalArgumentException(label + " must be a whole number."); }
    }

    private static double dbl(String s, String label) {
        try { return Double.parseDouble(s.trim()); }
        catch (Exception e) { throw new IllegalArgumentException(label + " must be a number."); }
    }

    private Map<String, String> parse(HttpExchange ex) throws IOException {
        Map<String, String> map = new HashMap<String, String>();
        ByteArrayOutputStream buf = new ByteArrayOutputStream();
        InputStream in = ex.getRequestBody();
        byte[] chunk = new byte[1024];
        int n;
        while ((n = in.read(chunk)) > 0) buf.write(chunk, 0, n);
        String body = new String(buf.toByteArray(), StandardCharsets.UTF_8);
        if (body.isEmpty()) return map;
        for (String pair : body.split("&")) {
            int i = pair.indexOf('=');
            if (i < 0) continue;
            map.put(URLDecoder.decode(pair.substring(0, i), "UTF-8"), URLDecoder.decode(pair.substring(i + 1), "UTF-8"));
        }
        return map;
    }

    private void send(HttpExchange ex, int code, String type, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        ex.getResponseHeaders().set("Content-Type", type + "; charset=utf-8");
        ex.sendResponseHeaders(code, bytes.length);
        ex.getResponseBody().write(bytes);
        ex.close();
    }
}
