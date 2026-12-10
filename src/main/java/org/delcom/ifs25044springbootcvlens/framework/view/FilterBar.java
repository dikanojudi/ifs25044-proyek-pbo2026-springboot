package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.domain.entity.CvSortOption;
import com.vaadin.flow.component.icon.VaadinIcon;
import com.vaadin.flow.component.orderedlayout.FlexComponent;
import com.vaadin.flow.component.orderedlayout.HorizontalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.data.value.ValueChangeMode;

/** Cari judul/ringkasan/skill + urutan (default: terbaru). */
public class FilterBar extends HorizontalLayout {

    private final TextField search = new TextField();
    private final Select<CvSortOption> sort = new Select<>();

    public FilterBar(Runnable onChange) {
        search.setPlaceholder("Cari judul, ringkasan, atau skill...");
        search.setPrefixComponent(VaadinIcon.SEARCH.create());
        search.setClearButtonVisible(true);
        search.setWidth("300px");
        search.setValueChangeMode(ValueChangeMode.LAZY);

        sort.setLabel("Urutkan");
        sort.setItems(CvSortOption.values());
        sort.setItemLabelGenerator(CvSortOption::label);
        sort.setEmptySelectionAllowed(false);
        sort.setValue(CvSortOption.NEWEST_FIRST);
        sort.setWidth("210px");

        search.addValueChangeListener(e -> onChange.run());
        sort.addValueChangeListener(e -> onChange.run());

        setAlignItems(FlexComponent.Alignment.END);
        getStyle().set("flex-wrap", "wrap");
        add(search, sort);
    }

    public String getKeyword() {
        return search.getValue();
    }

    public CvSortOption getSort() {
        return sort.getValue();
    }
}
