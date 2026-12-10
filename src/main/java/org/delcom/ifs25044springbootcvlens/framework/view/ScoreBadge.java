package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.adapter.presenter.CvLensPresenter;
import com.vaadin.flow.component.html.Span;

/** Lencana skor kecocokan berwarna (hijau/kuning/merah) beserta labelnya. */
public class ScoreBadge extends Span {

    public ScoreBadge(int score, CvLensPresenter presenter) {
        super(score + " - " + presenter.scoreLabel(score));
        addClassNames("score-badge", presenter.scoreCssClass(score));
    }
}
