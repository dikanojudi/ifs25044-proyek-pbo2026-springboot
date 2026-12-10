package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.adapter.presenter.CvLensPresenter;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobLevel;
import org.delcom.ifs25044springbootcvlens.domain.entity.JobPosting;
import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.usecase.JobUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.SkillUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.select.Select;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Dialog tambah/ubah lowongan (khusus admin). existing = null berarti lowongan baru. */
public class JobFormDialog extends AppDialog {

    public JobFormDialog(JobPosting existing, JobUseCase jobUseCase, SkillUseCase skillUseCase,
                         CvLensPresenter presenter, Runnable onSaved) {
        super(existing == null ? "Tambah Lowongan" : "Ubah Lowongan", existing == null ? "Baru" : "ID " + existing.getId());
        setWidth("min(720px, 95vw)");

        TextField title = new TextField("Posisi");
        TextField company = new TextField("Perusahaan");
        TextField field = new TextField("Bidang (mis. Backend, Frontend, Data)");
        Select<JobLevel> level = new Select<>();
        level.setLabel("Tingkat");
        level.setItems(JobLevel.values());
        level.setItemLabelGenerator(JobLevel::label);
        TextField location = new TextField("Lokasi");
        TextArea description = new TextArea("Deskripsi dan kualifikasi");
        description.setMinHeight("140px");

        List<Skill> catalog = skillUseCase.listSkills();
        MultiSelectComboBox<Skill> skills = new MultiSelectComboBox<>("Skill yang dibutuhkan");
        skills.setItems(catalog);
        skills.setItemLabelGenerator(Skill::getName);

        if (existing != null) {
            title.setValue(existing.getTitle());
            company.setValue(existing.getCompany());
            field.setValue(existing.getField());
            level.setValue(existing.getLevel());
            location.setValue(existing.getLocation());
            description.setValue(existing.getDescription());
            Set<Integer> ids = existing.getSkills().stream().map(Skill::getId).collect(Collectors.toSet());
            skills.select(catalog.stream().filter(s -> ids.contains(s.getId())).toList());
        }
        Widgets.fullWidth(title, company, field, level, location, description, skills);
        VerticalLayout body = new VerticalLayout(title, company, field, level, location, description, skills);
        body.setPadding(false);
        add(body);

        Button cancel = new Button("Batal", e -> close());
        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            try {
                List<Integer> skillIds = skills.getValue().stream().map(Skill::getId).toList();
                JobPosting saved = existing == null
                        ? jobUseCase.addJob(title.getValue(), company.getValue(), field.getValue(), level.getValue(),
                                location.getValue(), description.getValue(), skillIds)
                        : jobUseCase.updateJob(existing.getId(), title.getValue(), company.getValue(),
                                field.getValue(), level.getValue(), location.getValue(), description.getValue(),
                                skillIds);
                Notify.success(presenter.jobSavedMessage(saved));
                close();
                onSaved.run();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            }
        });
        addFooterButtons(cancel, save);
    }
}
