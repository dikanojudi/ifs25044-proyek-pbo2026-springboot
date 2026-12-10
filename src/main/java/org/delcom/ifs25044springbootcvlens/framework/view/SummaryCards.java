package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.domain.entity.CvLensSummary;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Span;

/** Kartu ringkasan: total CV, review AI, pencocokan, dan skor terbaik. */
public class SummaryCards extends Div {

    private final Span cvs = new Span("0");
    private final Span reviews = new Span("0");
    private final Span matches = new Span("0");
    private final Span best = new Span("0");

    public SummaryCards() {
        addClassName("summary-cards");
        add(card("Total CV", cvs, "total"),
                card("Review AI", reviews, "reviews"),
                card("Pencocokan", matches, "matches"),
                card("Skor Terbaik", best, "best"));
    }

    private static Div card(String label, Span value, String kind) {
        Span title = new Span(label);
        title.addClassName("summary-label");
        value.addClassName("summary-value");
        Div card = new Div(title, value);
        card.addClassNames("summary-card", "summary-" + kind);
        return card;
    }

    public void update(CvLensSummary summary) {
        cvs.setText(String.valueOf(summary.cvCount()));
        reviews.setText(String.valueOf(summary.reviewCount()));
        matches.setText(String.valueOf(summary.matchCount()));
        best.setText(String.valueOf(summary.bestScore()));
    }
}
