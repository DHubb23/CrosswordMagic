package edu.jsu.mcis.cs408.crosswordmagic.view;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.google.android.material.tabs.TabLayoutMediator;

import edu.jsu.mcis.cs408.crosswordmagic.databinding.TabContainerBinding;

public class TabLayoutContainer extends Fragment {

    private TabContainerBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = TabContainerBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        TabAdapter adapter = new TabAdapter(this);
        binding.pager.setAdapter(adapter);

        // Link the TabLayout and ViewPager2 using the Mediator
        new TabLayoutMediator(binding.tabLayout, binding.pager, (tab, position) -> {
            TabFragment fragment = (TabFragment) adapter.createFragment(position);
            tab.setText(fragment.getTabTitle());

        }).attach();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }


    private static class TabAdapter extends FragmentStateAdapter {

        public TabAdapter(@NonNull Fragment fragment) {
            super(fragment);
        }
        @NonNull
        @Override
        public Fragment createFragment(int position) {
            Fragment f;
            String t = (position == 0) ? "Puzzle" : "Clues";

            if (position == 0) f = new PuzzleFragment(t);
            else f = new ClueFragment(t);

            Bundle args = new Bundle();
            args.putString("title_key", t);
            f.setArguments(args);

            return f;

        }

        @Override
        public int getItemCount() {
            return 2;
        }
    }
}

