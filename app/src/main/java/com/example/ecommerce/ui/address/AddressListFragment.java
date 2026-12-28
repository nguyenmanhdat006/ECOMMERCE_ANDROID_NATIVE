package com.example.ecommerce.ui.address;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecommerce.R;
import com.example.ecommerce.ui.common.AppNotice;
import com.example.ecommerce.databinding.FragmentAddressListBinding;
import com.example.ecommerce.model.Address;
import com.example.ecommerce.ui.common.ConfirmDialog;
import com.example.ecommerce.util.CheckoutSession;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AddressViewModel;
import com.google.gson.Gson;

import java.util.List;





public class AddressListFragment extends Fragment {

    private FragmentAddressListBinding binding;
    private AddressViewModel viewModel;
    private AddressAdapter adapter;
    private boolean selectMode;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAddressListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(AddressViewModel.class);
        selectMode = getArguments() != null && getArguments().getBoolean(Constants.ARG_SELECT_MODE, false);

        binding.toolbar.setTitle("Sổ địa chỉ");

        adapter = new AddressAdapter(new AddressAdapter.OnAddressActionListener() {
            @Override
            public void onClick(Address address) {
                if (selectMode) {
                    CheckoutSession.setSelectedAddress(address);
                    NavHostFragment.findNavController(AddressListFragment.this).popBackStack();
                }
            }

            @Override
            public void onEdit(Address address) {
                openForm(address);
            }

            @Override
            public void onDelete(Address address) {
                confirmDelete(address);
            }

            @Override
            public void onSetDefault(Address address) {
                CheckoutSession.setSelectedAddress(address);
                if (adapter != null) {
                    adapter.notifyDataSetChanged();
                }
                Toast.makeText(requireContext(), "Đã đặt làm địa chỉ mặc định", Toast.LENGTH_SHORT).show();
            }
        });
        binding.addressList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.addressList.setAdapter(adapter);

        binding.addButton.setOnClickListener(v -> openForm(null));

        viewModel.getAddresses().observe(getViewLifecycleOwner(), this::render);
        viewModel.getMessage().observe(getViewLifecycleOwner(), message -> {
            if (message != null) {
                AppNotice.error(this, message);
                viewModel.clearMessage();
            }
        });
    }


    @Override
    public void onResume() {
        super.onResume();
        viewModel.load();
    }

    private void render(Resource<List<Address>> result) {
        switch (result.status) {
            case LOADING:
                if (adapter.getItemCount() == 0) {
                    binding.stateView.showLoading();
                }
                break;
            case SUCCESS:
                if (result.data == null || result.data.isEmpty()) {
                    binding.addressList.setVisibility(View.GONE);
                    binding.stateView.showEmpty("Bạn chưa có địa chỉ nào.", R.drawable.ic_location);
                } else {
                    binding.stateView.hide();
                    binding.addressList.setVisibility(View.VISIBLE);
                    adapter.submit(result.data);
                }
                break;
            case ERROR:
                binding.addressList.setVisibility(View.GONE);
                binding.stateView.showProtectedError(this, result, v -> viewModel.load());
                break;
        }
    }


    private void openForm(@Nullable Address address) {
        Bundle args = new Bundle();
        if (address != null) {
            args.putString(Constants.ARG_ADDRESS_JSON, new Gson().toJson(address));
        }
        NavHostFragment.findNavController(this).navigate(R.id.addressFormFragment, args);
    }

    private void confirmDelete(final Address address) {
        ConfirmDialog.show(requireContext(), "Xóa địa chỉ?", address.getFullLine(), "Xóa", true, () -> {

            Address selected = CheckoutSession.getSelectedAddress();
            if (selected != null && selected.id.equals(address.id)) {
                CheckoutSession.setSelectedAddress(null);
            }
            viewModel.delete(address);
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
