package ru.mirea.samsonova.cloudid.presentation.atlas;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import ru.mirea.samsonova.cloudid.R;
import ru.mirea.samsonova.cloudid.domain.models.Sighting;
import ru.mirea.samsonova.cloudid.presentation.ScreenRise;
import ru.mirea.samsonova.cloudid.presentation.vm.CloudViewModelFactory;
import ru.mirea.samsonova.cloudid.presentation.vm.HomeViewModel;

public class AtlasFragment extends Fragment {
    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_atlas, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        RecyclerView recycler = view.findViewById(R.id.recyclerAtlas);
        View empty = view.findViewById(R.id.groupEmpty);
        TextView textEmpty = view.findViewById(R.id.textEmpty);
        recycler.setLayoutManager(new LinearLayoutManager(requireContext()));
        SightingRowAdapter adapter = new SightingRowAdapter(this::open);
        recycler.setAdapter(adapter);
        HomeViewModel viewModel = new ViewModelProvider(requireActivity(), new CloudViewModelFactory())
                .get(HomeViewModel.class);
        viewModel.library().observe(getViewLifecycleOwner(), library -> {
            if (library == null) {
                return;
            }
            boolean showEmpty = library.atlas.isEmpty();
            empty.setVisibility(showEmpty ? View.VISIBLE : View.GONE);
            recycler.setVisibility(showEmpty ? View.GONE : View.VISIBLE);
            if (showEmpty) {
                textEmpty.setText(library.atlasEmpty);
            }
            List<Sighting> sightings = new ArrayList<>();
            Map<String, String> images = new HashMap<>();
            for (HomeViewModel.AtlasRow row : library.atlas) {
                sightings.add(new Sighting(row.id, row.code, row.name, row.note, "", row.photoUri));
                images.put(row.code, row.image);
            }
            adapter.setItems(sightings, images);
        });
        ScreenRise.play(view);
    }

    private void open(Sighting sighting) {
        Bundle args = new Bundle();
        args.putString("code", sighting.getCloudCode());
        args.putString("photo", sighting.getPhotoUri());
        args.putInt("sightingId", sighting.getId());
        args.putString("note", sighting.getNote());
        Navigation.findNavController(requireView()).navigate(R.id.action_atlas_to_details, args);
    }
}
