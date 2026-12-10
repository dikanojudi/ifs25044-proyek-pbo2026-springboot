package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.adapter.presenter.CvLensPresenter;
import org.delcom.ifs25044springbootcvlens.domain.entity.MatchResult;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.H4;
import com.vaadin.flow.component.html.ListItem;
import com.vaadin.flow.component.html.Paragraph;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.html.UnorderedList;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import java.util.List;

/** Tampilan hasil review CV dan hasil pencocokan (dipakai dialog preview dan dialog detail). */
public final class ResultPanels {

    private ResultPanels() {
    }

    public static Component review(String summary, List<String> strengths, List<String> weaknesses,
                                   List<String> suggestions) {
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        panel.add(new Paragraph(summary),
                section("Kekuatan", strengths, "plus"),
                section("Kelemahan", weaknesses, "minus"),
                section("Saran perbaikan", suggestions, "todo"));
        return panel;
    }

    public static Component match(MatchResult result, CvLensPresenter presenter) {
        VerticalLayout panel = new VerticalLayout();
        panel.setPadding(false);
        Span parts = new Span("Skor aturan " + result.getRuleScore() + ", skor AI " + result.getAiScore()
                + " (70% aturan, 30% AI)");
        parts.addClassName("muted");
        panel.add(new ScoreBadge(result.getFinalScore(), presenter), parts,
                chips("Skill yang cocok", result.getMatchedSkills(), "skill-match"),
                chips("Skill yang masih kurang", result.getMissingSkills(), "skill-gap"),
                new Paragraph(result.getAdvice()),
                section("Saran belajar", result.getLearningSuggestions(), "todo"));
        return panel;
    }

    private static Component section(String title, List<String> items, String kind) {
        Div box = new Div(new H4(title));
        UnorderedList list = new UnorderedList();
        items.forEach(item -> list.add(new ListItem(item)));
        list.addClassNames("result-list", "result-" + kind);
        box.add(list);
        return box;
    }

    private static Component chips(String title, List<String> items, String cssClass) {
        Div box = new Div(new H4(title));
        Div row = new Div();
        row.addClassName("skill-chips");
        items.forEach(name -> {
            Span chip = new Span(name);
            chip.addClassNames("skill-chip", cssClass);
            row.add(chip);
        });
        box.add(row);
        if (items.isEmpty()) {
            box.add(new Span("-"));
        }
        return box;
    }
}
