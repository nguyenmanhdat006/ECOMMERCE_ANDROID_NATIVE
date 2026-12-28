package com.example.ecommerce.ui.admin.receipt;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.navigation.fragment.NavHostFragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecommerce.R;
import com.example.ecommerce.databinding.FragmentReceiptListBinding;
import com.example.ecommerce.model.Receipt;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminReceiptViewModel;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

// B6.1 Danh sách phiếu nhập kho (Admin). Bấm một phiếu để xem chi tiết; nút + trên thanh tiêu đề để tạo phiếu mới.
// Thứ tự trong file: dựng màn hình → chuẩn bị giao diện → nhận dữ liệu → người dùng bấm.
public class ReceiptListFragment extends Fragment {

    private FragmentReceiptListBinding binding;
    private AdminReceiptViewModel viewModel;
    private ReceiptAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentReceiptListBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        viewModel = new ViewModelProvider(this).get(AdminReceiptViewModel.class);

        setupToolbar();
        setupList();
        viewModel.getReceipts().observe(getViewLifecycleOwner(), resource -> showReceipts(resource));
        AdminNav.onDataChanged(this, R.id.adminInventoryFragment, () -> viewModel.loadReceipts()); // vừa tạo, sửa, xóa phiếu ở màn sau

        viewModel.loadReceipts();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupToolbar() {
        binding.toolbar.setAction(1, R.drawable.ic_add, "Tạo phiếu nhập", v -> openForm(null));
    }

    private void setupList() {
        adapter = new ReceiptAdapter(receipt -> openDetail(receipt));
        binding.receiptList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.receiptList.setAdapter(adapter);
    }

    private void showReceipts(Resource<List<Receipt>> resource) {
        switch (resource.status) {
            case LOADING:
                if (adapter.getItemCount() == 0) {
                    binding.stateView.showLoading();
                }
                break;
            case SUCCESS:
                List<Receipt> list = resource.data == null ? new ArrayList<Receipt>() : resource.data;
                if (list.isEmpty()) {
                    binding.receiptList.setVisibility(View.GONE);
                    binding.stateView.showEmpty("Chưa có phiếu nhập nào", R.drawable.ic_orders);
                    return;
                }
                sortNewestFirst(list);
                binding.stateView.hide();
                binding.receiptList.setVisibility(View.VISIBLE);
                adapter.submit(list);
                break;
            case ERROR:
                binding.receiptList.setVisibility(View.GONE);
                binding.stateView.showProtectedError(this, resource, v -> viewModel.loadReceipts());
                break;
        }
    }

    // Phiếu mới nhất ở đầu danh sách (ngày dạng ISO nên so sánh chữ là đúng thứ tự thời gian)
    private void sortNewestFirst(List<Receipt> receipts) {
        Collections.sort(receipts, (a, b) -> {
            String dateA = a.receiptDate == null ? "" : a.receiptDate;
            String dateB = b.receiptDate == null ? "" : b.receiptDate;
            return dateB.compareTo(dateA);
        });
    }

    private void openDetail(Receipt receipt) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_RECEIPT_ID, receipt.id);
        NavHostFragment.findNavController(this).navigate(R.id.adminReceiptDetailFragment, args);
    }

    // receiptId = null: tạo phiếu mới
    private void openForm(String receiptId) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_RECEIPT_ID, receiptId);
        NavHostFragment.findNavController(this).navigate(R.id.adminReceiptFormFragment, args);
    }
}