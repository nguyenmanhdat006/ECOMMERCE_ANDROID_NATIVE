package com.example.ecommerce.ui.admin;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentAdminPlaceholderBinding;
import com.example.ecommerce.util.Constants;

// Màn chờ cho chức năng quản trị chưa làm: hiện tên màn và người phụ trách.
// Tên và người phụ trách khai báo sẵn trong nav_graph.xml (thẻ argument).
public class AdminPlaceholderFragment extends Fragment {

    private FragmentAdminPlaceholderBinding binding;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAdminPlaceholderBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        Bundle args = requireArguments();
        String title = args.getString(Constants.ARG_TITLE);
        String owner = args.getString(Constants.ARG_OWNER);

        binding.toolbar.setTitle(title);
        binding.stateView.showEmpty("Đang phát triển\n" + owner, R.drawable.ic_settings);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
