package org.delcom.ifs25044springbootcvlens.framework.view;

import org.delcom.ifs25044springbootcvlens.adapter.presenter.CvLensPresenter;
import org.delcom.ifs25044springbootcvlens.adapter.storage.FileStorage;
import org.delcom.ifs25044springbootcvlens.domain.entity.Cv;
import org.delcom.ifs25044springbootcvlens.domain.entity.Skill;
import org.delcom.ifs25044springbootcvlens.domain.entity.User;
import org.delcom.ifs25044springbootcvlens.domain.exception.DomainException;
import org.delcom.ifs25044springbootcvlens.usecase.CvUseCase;
import org.delcom.ifs25044springbootcvlens.usecase.SkillUseCase;
import com.vaadin.flow.component.button.Button;
import com.vaadin.flow.component.button.ButtonVariant;
import com.vaadin.flow.component.combobox.MultiSelectComboBox;
import com.vaadin.flow.component.orderedlayout.VerticalLayout;
import com.vaadin.flow.component.progressbar.ProgressBar;
import com.vaadin.flow.component.textfield.TextArea;
import com.vaadin.flow.component.textfield.TextField;
import com.vaadin.flow.component.upload.Upload;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/** Dialog tambah/ubah CV. existing = null berarti CV baru. */
public class CvFormDialog extends AppDialog {

    public CvFormDialog(User me, Cv existing, CvUseCase cvUseCase, SkillUseCase skillUseCase,
                        FileStorage storage, CvLensPresenter presenter, Runnable onSaved) {
        super(existing == null ? "Tambah CV" : "Ubah CV", existing == null ? "Baru" : "ID " + existing.getId());
        setWidth("min(720px, 95vw)");

        TextField title = new TextField("Judul CV");
        title.setPlaceholder("mis. CV Backend Developer");
        TextArea summary = new TextArea("Ringkasan diri");
        summary.setMinHeight("100px");
        TextArea education = new TextArea("Pendidikan");
        education.setPlaceholder("Institusi, jurusan, tahun");
        TextArea experience = new TextArea("Pengalaman dan proyek");
        experience.setMinHeight("140px");
        experience.setPlaceholder("Peran kamu dan hasilnya, sebaiknya dengan angka");

        List<Skill> catalog = skillUseCase.listSkills();
        MultiSelectComboBox<Skill> skills = new MultiSelectComboBox<>("Skill");
        skills.setItems(catalog);
        skills.setItemLabelGenerator(Skill::getName);
        TextField newSkills = new TextField("Skill lain (pisahkan dengan koma)");
        newSkills.setPlaceholder("mis. Kafka, Terraform");

        if (existing != null) {
            title.setValue(existing.getTitle());
            summary.setValue(existing.getSummary());
            education.setValue(existing.getEducation());
            experience.setValue(existing.getExperience());
            Set<Integer> ownedIds = existing.getSkills().stream().map(Skill::getId).collect(Collectors.toSet());
            skills.select(catalog.stream().filter(s -> ownedIds.contains(s.getId())).toList());
        }
        Widgets.fullWidth(title, summary, education, experience, skills, newSkills);

        ImageUpload.Pending pending = new ImageUpload.Pending();
        Upload photo = ImageUpload.create(pending, "Pilih foto CV (opsional)");
        ProgressBar bar = Widgets.progressBar();
        VerticalLayout body = new VerticalLayout(title, summary, education, experience, skills, newSkills,
                photo, bar);
        body.setPadding(false);
        add(body);

        Button cancel = new Button("Batal", e -> close());
        Button save = new Button("Simpan");
        save.addThemeVariants(ButtonVariant.LUMO_PRIMARY);
        save.addClickListener(e -> {
            bar.setVisible(true);
            save.setEnabled(false);
            try {
                String photoPath = pending.data == null ? null : storage.store(pending.name, pending.data);
                List<Integer> skillIds = skills.getValue().stream().map(Skill::getId).toList();
                Cv saved = existing == null
                        ? cvUseCase.addCv(me.getId(), title.getValue(), summary.getValue(), education.getValue(),
                                experience.getValue(), skillIds, newSkills.getValue(), photoPath)
                        : cvUseCase.updateCv(me.getId(), existing.getId(), title.getValue(), summary.getValue(),
                                education.getValue(), experience.getValue(), skillIds, newSkills.getValue(),
                                photoPath);
                Notify.success(presenter.cvSavedMessage(saved));
                close();
                onSaved.run();
            } catch (DomainException ex) {
                Notify.error(ex.getMessage());
            } finally {
                bar.setVisible(false);
                save.setEnabled(true);
            }
        });
        addFooterButtons(cancel, save);
    }
}
