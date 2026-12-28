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
import androidx.recyclerview.widget.RecyclerView;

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
        viewModel.getLoadingMore().observe(getViewLifecycleOwner(),
                loading -> binding.loadMoreProgress.setVisibility(Boolean.TRUE.equals(loading) ? View.VISIBLE : View.GONE));
        AdminNav.onDataChanged(this, R.id.adminInventoryFragment, () -> viewModel.loadReceipts());

        viewModel.loadReceipts();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }

    private void setupToolbar() {
        binding.createReceiptButton.setOnClickListener(v -> openForm(null));
    }

    private void setupList() {
        adapter = new ReceiptAdapter(receipt -> openDetail(receipt));
        LinearLayoutManager layoutManager = new LinearLayoutManager(requireContext());
        binding.receiptList.setLayoutManager(layoutManager);
        binding.receiptList.setAdapter(adapter);
        binding.receiptList.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                boolean nearEnd = layoutManager.findLastVisibleItemPosition() >= adapter.getItemCount() - 3;
                if (dy > 0 && nearEnd) {
                    viewModel.loadMoreReceipts();
                }
            }
        });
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
                    updateSummary(list);
                    binding.receiptList.setVisibility(View.GONE);
                    binding.stateView.showEmpty("Chưa có phiếu nhập nào", R.drawable.ic_orders);
                    return;
                }
                sortNewestFirst(list);
                updateSummary(list);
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

    private void updateSummary(List<Receipt> receipts) {
        int pending = 0;
        int approved = 0;
        for (Receipt receipt : receipts) {
            if (Receipt.PENDING.equals(receipt.status)) {
                pending++;
            } else if (Receipt.APPROVED.equals(receipt.status)) {
                approved++;
            }
        }
        binding.pendingCount.setText(String.valueOf(pending));
        binding.approvedCount.setText(String.valueOf(approved));
        binding.loadedCount.setText(String.valueOf(approved));
    }


    private void sortNewestFirst(List<Receipt> receipts) {
        Collections.sort(receipts, (a, b) -> {
            boolean aPending = Receipt.PENDING.equals(a.status);
            boolean bPending = Receipt.PENDING.equals(b.status);
            if (aPending != bPending) {
                return aPending ? -1 : 1;
            }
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


    private void openForm(String receiptId) {
        Bundle args = new Bundle();
        args.putString(Constants.ARG_RECEIPT_ID, receiptId);
        NavHostFragment.findNavController(this).navigate(R.id.adminReceiptFormFragment, args);
    }
}
