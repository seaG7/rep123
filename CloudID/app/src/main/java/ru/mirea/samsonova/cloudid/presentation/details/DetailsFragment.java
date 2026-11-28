package ru.mirea.samsonova.cloudid.presentation.details;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;

import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import ru.mirea.samsonova.cloudid.R;
import ru.mirea.samsonova.cloudid.presentation.ScreenRise;
import ru.mirea.samsonova.cloudid.presentation.auth.AuthActivity;
import ru.mirea.samsonova.cloudid.presentation.vm.CloudViewModelFactory;
import ru.mirea.samsonova.cloudid.presentation.vm.DetailsViewModel;

public class DetailsFragment extends Fragment {
    private static final String ARG_CODE = "code";
    private static final String ARG_PHOTO = "photo";
    private static final String ARG_SIGHTING_ID = "sightingId";
    private static final String ARG_NOTE = "note";

    public static DetailsFragment newInstance(String code, String photo) {
        DetailsFragment fragment = new DetailsFragment();
        Bundle args = new Bundle();
        args.putString(ARG_CODE, code);
        args.putString(ARG_PHOTO, photo);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_details, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        View back = view.findViewById(R.id.buttonBack);
        View content = view.findViewById(R.id.detailsContent);
        int basePadding = content.getPaddingBottom();
        ViewCompat.setOnApplyWindowInsetsListener(view, (target, insets) -> {
            Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            back.setTranslationY(bars.top);
            content.setPadding(
                    content.getPaddingLeft(),
                    content.getPaddingTop(),
                    content.getPaddingRight(),
                    basePadding + bars.bottom
            );
            return insets;
        });
        back.setOnClickListener(v -> Navigation.findNavController(view).popBackStack());

        ImageView hero = view.findViewById(R.id.imageHero);
        TextView title = view.findViewById(R.id.textTitle);
        TextView latin = view.findViewById(R.id.textLatin);
        TextView extract = view.findViewById(R.id.textExtract);
        TextInputEditText editNote = view.findViewById(R.id.editNote);
        View noteBox = (View) editNote.getParent();
        while (noteBox != null && !(noteBox instanceof TextInputLayout)) {
            noteBox = noteBox.getParent() instanceof View ? (View) noteBox.getParent() : null;
        }
        View noteField = noteBox;
        MaterialButton buttonSave = view.findViewById(R.id.buttonSave);
        MaterialButton buttonDelete = view.findViewById(R.id.buttonDelete);
        View cardGuest = view.findViewById(R.id.cardGuest);
        TextView notice = view.findViewById(R.id.textNotice);
        DetailsViewModel viewModel = new ViewModelProvider(this, new CloudViewModelFactory())
                .get(DetailsViewModel.class);
        buttonSave.setOnClickListener(v -> {
            String note = editNote.getText() == null ? "" : editNote.getText().toString();
            viewModel.save(note);
        });
        buttonDelete.setOnClickListener(v -> viewModel.delete());
        view.findViewById(R.id.buttonOpenAuth).setOnClickListener(v -> {
            Intent intent = new Intent(requireContext(), AuthActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });
        viewModel.deleted().observe(getViewLifecycleOwner(), event -> {
            Boolean done = event == null ? null : event.take();
            if (Boolean.TRUE.equals(done)) {
                Navigation.findNavController(view).popBackStack();
            }
        });
        viewModel.card().observe(getViewLifecycleOwner(), card -> {
            if (card == null) {
                return;
            }
            title.setText(card.title);
            latin.setText(card.latin);
            extract.setText(card.extract);
            if (card.image != null && !card.image.isEmpty()) {
                Glide.with(hero)
                        .load(card.image)
                        .placeholder(R.drawable.bg_stat)
                        .error(R.drawable.art_sky)
                        .centerCrop()
                        .into(hero);
            }
            if (card.guest) {
                if (noteField != null) {
                    noteField.setVisibility(View.GONE);
                }
                buttonSave.setVisibility(View.GONE);
                buttonDelete.setVisibility(View.GONE);
                cardGuest.setVisibility(View.VISIBLE);
                notice.setText("Атлас и заметки доступны после входа. Гость смотрит небо и каталог.");
                return;
            }
            if (noteField != null) {
                noteField.setVisibility(View.VISIBLE);
            }
            if (card.sightingId > 0) {
                if (editNote.getText() == null || editNote.getText().length() == 0) {
                    editNote.setText(card.note);
                }
                editNote.setEnabled(false);
                buttonSave.setVisibility(View.GONE);
                buttonDelete.setVisibility(View.VISIBLE);
            } else {
                editNote.setEnabled(!card.saved);
                buttonSave.setVisibility(View.VISIBLE);
                buttonDelete.setVisibility(View.GONE);
                buttonSave.setEnabled(!card.saved);
                buttonSave.setText(card.saved ? "В атласе" : "В атлас");
            }
            if (card.saveError != null) {
                cardGuest.setVisibility(View.VISIBLE);
                notice.setText(card.saveError);
            } else {
                cardGuest.setVisibility(View.GONE);
            }
        });
        Bundle args = getArguments();
        String code = args == null ? null : args.getString(ARG_CODE);
        String photo = args == null ? null : args.getString(ARG_PHOTO);
        int sightingId = args == null ? 0 : args.getInt(ARG_SIGHTING_ID, 0);
        String existingNote = args == null ? "" : args.getString(ARG_NOTE, "");
        viewModel.open(code, photo, sightingId, existingNote);
        ScreenRise.play(view.findViewById(R.id.detailsRoot));
    }
}
