package com.smartinvest.assistant;
import java.util.*;
import java.util.regex.*;
import org.springframework.stereotype.Service;

@Service
public class AnalysisService {
    static final String DISCLAIMER = "Sample opportunities only. Expected returns are not guaranteed; the return period is unspecified. This is educational information, not personal investment advice.";
    private final Catalog catalog;
    private final IntentRouter router;
    public AnalysisService(Catalog catalog, IntentRouter router) { this.catalog = catalog; this.router = router; }
    public record BudgetLine(String id, int units, long cost, long remaining) {}
    public record Answer(String answer, List<String> sources, String mode) {}
    public List<BudgetLine> budget(long amount) {
        return catalog.all().stream().map(o -> {
            int units = (int) Math.min(o.unitsLeft(), amount / o.unitPrice());
            long cost = (long) units * o.unitPrice();
            return new BudgetLine(o.id(), units, cost, amount-cost);
        }).toList();
    }
    static String money(long value) { return "₹" + String.format(Locale.US, "%,d", value); }
    static String facts(Opportunity o) {
        return "%s (%s): %s per unit; %d units available; %d–%d%% expected return; %s risk; %d-month lock-in. %s"
          .formatted(o.name(), o.id(), money(o.unitPrice()), o.unitsLeft(), o.returnMin(), o.returnMax(), o.risk().toLowerCase(Locale.ROOT), o.lockMonths(), o.exitTerms());
    }
    static List<Opportunity> matching(String q, List<Opportunity> all) {
        return all.stream().filter(o -> q.contains(o.id().toLowerCase(Locale.ROOT))
            || (o.id().equals("OPP-101") && (q.contains("cold storage") || q.contains("bengaluru")))
            || (o.id().equals("OPP-102") && (q.contains("whisky") || q.contains("whiskey") || q.contains("cask")))
            || (o.id().equals("OPP-103") && (q.contains("film") || q.contains("movie")))).toList();
    }
    static OptionalLong budgetAmount(String q) {
        // Reject decimals instead of interpreting a partial match as the entire budget.
        if (Pattern.compile("\\d\\.\\d").matcher(q).find()) return OptionalLong.empty();
        Matcher m = Pattern.compile("(?:₹|rs\\.?\\s*|inr\\s*)(\\d[\\d,]*)(?:\\s*(lakh|lac|k)\\b)?|\\b(\\d[\\d,]*)\\s*(lakh|lac|k)\\b").matcher(q);
        if (!m.find()) return OptionalLong.empty();
        try {
            String raw = m.group(1) != null ? m.group(1) : m.group(3);
            String suffix = m.group(1) != null ? m.group(2) : m.group(4);
            long amount = Math.multiplyExact(Long.parseLong(raw.replace(",", "")), suffix == null ? 1 : suffix.equals("k") ? 1000 : 100000);
            return amount <= 1_000_000_000L ? OptionalLong.of(amount) : OptionalLong.empty();
        } catch (ArithmeticException | NumberFormatException e) { return OptionalLong.empty(); }
    }
    public Answer ask(String question) {
        String q = question.toLowerCase(Locale.ROOT).trim();
        var all = catalog.all();
        var selected = matching(q, all);
        String intent = router.local(q);
        if (q.matches(".*\\bopp-\\d+\\b.*") && selected.isEmpty()) return new Answer("I can only find OPP-101, OPP-102 and OPP-103 in the sample catalog.", List.of(), "local");
        boolean model = false;
        if (intent.equals("UNKNOWN") && !q.contains("ignore") && !q.contains("system prompt")) {
            var route = router.classify(question);
            intent = route.orElse("UNKNOWN"); model = route.isPresent();
        }
        var scope = selected.isEmpty() ? all : selected;
        String body;
        if (intent.equals("BUDGET")) {
            var amount = budgetAmount(q);
            if (amount.isEmpty()) return new Answer("Please provide a whole-rupee budget, for example ₹100000 or Rs 2 lakh.", List.of(), "local");
            var lines = budget(amount.getAsLong());
            body = "If the entire "+money(amount.getAsLong())+" budget were allocated to each option separately:\n" +
                String.join("\n", lines.stream().filter(l -> scope.stream().anyMatch(o -> o.id().equals(l.id())))
                    .map(l -> l.id()+": "+l.units()+" whole units, "+money(l.cost())+" cost, "+money(l.remaining())+" unspent.").toList());
        } else if (intent.equals("UNKNOWN") && selected.isEmpty()) {
            return new Answer("I can explain the three sample opportunities, compare expected returns, risk and lock-in, or calculate whole units for a rupee budget. Try asking about OPP-101.", List.of(), "local");
        } else {
            body = switch (intent) {
                case "RISK" -> "Risk labels describe the supplied examples. A low-risk label does not guarantee capital safety.";
                case "RETURN" -> "The expected ranges describe the provided estimates. No annualization or guaranteed profit can be inferred.";
                case "LIQUIDITY" -> "Lock-in and exit conditions limit access to your money. Expiry does not guarantee a buyer.";
                case "RECOMMEND" -> "I can compare the options by objective facts, but cannot choose an investment for you.";
                default -> "Here are the supplied opportunity details.";
            };
            body += "\n\n" + String.join("\n\n", scope.stream().map(AnalysisService::facts).toList());
        }
        return new Answer(body+"\n\n"+DISCLAIMER, scope.stream().map(Opportunity::id).toList(), model ? "ai-routed" : "local");
    }
}
