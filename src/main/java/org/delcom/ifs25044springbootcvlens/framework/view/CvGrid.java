package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.adapter.presenter.CvLensPresenter;
import com.vaadin.flow.component.Component;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.grid.Grid;
import com.vaadin.flow.component.html.Div;
import com.vaadin.flow.component.html.Image;
import com.vaadin.flow.component.html.Span;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.data.renderer.ComponentRenderer;
import java.util.Comparator;
import java.util.function.Consumer;

/** Grid CV untuk halaman pengguna (ada aksi) dan admin (read-only, tanpa aksi). */
public class CvGrid extends Grid<Cv> {

    /** Callback aksi; null berarti read-only. */
    public record Actions(Consumer<Cv> onOpen, Consumer<Cv> onEdit, Consumer<Cv> onDelete) {
    }

    public CvGrid(CvLensPresenter presenter, Actions actions) {
        super(Cv.class, false);
        addColumn(Cv::getId).setHeader("ID").setSortable(true).setAutoWidth(true).setFlexGrow(0);
        addColumn(new ComponentRenderer<>(this::photoCell)).setHeader("Foto").setAutoWidth(true).setFlexGrow(0);
        addColumn(Cv::getTitle).setHeader("Judul").setSortable(true).setFlexGrow(1);
        addColumn(new ComponentRenderer<>(CvGrid::skillCell)).setHeader("Skill")
                .setComparator(Comparator.comparingInt((Cv cv) -> cv.getSkills().size())).setFlexGrow(1);
        addColumn(cv -> presenter.formatDateTime(cv.getCreatedAt())).setHeader("Dibuat")
                .setComparator(Comparator.comparing(Cv::getCreatedAt)).setAutoWidth(true);
        if (actions != null) {
            addColumn(new ComponentRenderer<>(cv -> actionCell(cv, actions))).setHeader("Aksi")
                    .setAutoWidth(true).setFlexGrow(0);
        }
        GridStyles.apply(this);
    }

    private Component photoCell(Cv cv) {
        if (cv.getPhotoPath() == null) {
            return new Span("-");
        }
        String src = "/uploads/" + cv.getPhotoPath();
        Image thumb = new Image(src, "Foto CV " + cv.getId());
        thumb.setHeight("40px");
        thumb.getStyle().set("cursor", "zoom-in").set("border-radius", "6px");
        thumb.addClickListener(e -> new ImagePreviewDialog(src, "Foto CV [" + cv.getId() + "]").open());
        return thumb;
    }

    private static Component skillCell(Cv cv) {
        Div box = new Div();
        box.addClassName("skill-chips");
        cv.skillNames().stream().limit(6).forEach(name -> {
            Span chip = new Span(name);
            chip.addClassName("skill-chip");
            box.add(chip);
        });
        if (cv.getSkills().size() > 6) {
            Span more = new Span("+" + (cv.getSkills().size() - 6));
            more.addClassName("skill-chip");
            box.add(more);
        }
        return box;
    }

    private static Component actionCell(Cv cv, Actions actions) {
        Button open = new Button("Buka", VaadinIcon.EYE.create(), e -> actions.onOpen().accept(cv));
        open.addThemeVariants(ButtonVariant.LUMO_SMALL);
        Button edit = new Button(VaadinIcon.EDIT.create(), e -> actions.onEdit().accept(cv));
        edit.addThemeVariants(ButtonVariant.LUMO_TERTIARY);
        edit.setAriaLabel("Ubah CV " + cv.getId());
        Button delete = new Button(VaadinIcon.TRASH.create(), e -> actions.onDelete().accept(cv));
        delete.addThemeVariants(ButtonVariant.LUMO_TERTIARY, ButtonVariant.LUMO_ERROR);
        delete.setAriaLabel("Hapus CV " + cv.getId());
        return new HorizontalLayout(open, edit, delete);
    }
}
