package com.example.ecommerce.ui.admin.receipt;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.ecommerce.databinding.FragmentReceiptFormBinding;
import com.example.ecommerce.model.Product;
import com.example.ecommerce.model.ProductVariant;
import com.example.ecommerce.model.Receipt;
import com.example.ecommerce.ui.admin.AdminNav;
import com.example.ecommerce.util.Constants;
import com.example.ecommerce.util.Formatters;
import com.example.ecommerce.util.Resource;
import com.example.ecommerce.viewmodel.AdminReceiptViewModel;
import com.google.android.material.textfield.TextInputLayout;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import java.util.Locale;





public class ReceiptFormFragment extends Fragment implements VariantPickerSheet.Listener {

    private static final String TAG_PICKER = "variant_picker";

    private FragmentReceiptFormBinding binding;
    private AdminReceiptViewModel viewModel;
    private ReceiptLineAdapter lineAdapter;
    private String receiptId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentReceiptFormBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        receiptId = requireArguments().getString(Constants.ARG_RECEIPT_ID);
        viewModel = new ViewModelProvider(this).get(AdminReceiptViewModel.class);

        setupLines();
        binding.addLineButton.setOnClickListener(v -> openPicker());
        binding.saveButton.setOnClickListener(v -> save());
        viewModel.getActionResult().observe(getViewLifecycleOwner(), result -> showSaveResult(result));

        if (receiptId == null) {
            startCreating(savedInstanceState);
        } else {
            startEditing();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }




    private void setupLines() {
        lineAdapter = new ReceiptLineAdapter(viewModel.getFormLines(), new ReceiptLineAdapter.Listener() {
            @Override
            public void onLineChanged() {
                updateTotal();
            }

            @Override
            public void onRemoveLine(int position) {
                viewModel.getFormLines().remove(position);
                lineAdapter.notifyDataSetChanged();
                refreshLines();
            }
        });
        binding.lineList.setLayoutManager(new LinearLayoutManager(requireContext()));
        binding.lineList.setAdapter(lineAdapter);
    }


    private void startCreating(@Nullable Bundle savedInstanceState) {
        binding.toolbar.setTitle("Tạo phiếu nhập");
        binding.saveButton.setText("Tạo phiếu");
        if (savedInstanceState == null) {
            String suggested = "PN-" + new SimpleDateFormat("yyMMddHHmmss", Locale.US).format(new Date());
            binding.numberInput.setText(suggested);
        }
        refreshLines();
    }


    private void startEditing() {
        binding.toolbar.setTitle("Sửa phiếu nhập");
        binding.saveButton.setText("Lưu thay đổi");
        viewModel.getReceipt().observe(getViewLifecycleOwner(), resource -> showOldReceipt(resource));
        viewModel.loadReceipt(receiptId);
    }

    private void showOldReceipt(Resource<Receipt> resource) {
        switch (resource.status) {
            case LOADING:
                binding.scroll.setVisibility(View.GONE);
                binding.stateView.showLoading();
                break;
            case SUCCESS:
                binding.stateView.hide();
                binding.scroll.setVisibility(View.VISIBLE);
                fillForm(resource.data);
                break;
            case ERROR:
                binding.scroll.setVisibility(View.GONE);
                binding.stateView.showProtectedError(this, resource, v -> viewModel.loadReceipt(receiptId));
                break;
        }
    }


    private void fillForm(Receipt receipt) {
        if (viewModel.isFormFilled()) {
            return;
        }
        if (!Receipt.PENDING.equals(receipt.status)) {
            Toast.makeText(requireContext(), "Chỉ sửa được phiếu đang chờ duyệt", Toast.LENGTH_LONG).show();
            requireActivity().getOnBackPressedDispatcher().onBackPressed();
            return;
        }
        viewModel.setFormFilled(true);
        binding.numberInput.setText(receipt.receiptNumber);
        binding.supplierInput.setText(receipt.supplierName);
        binding.notesInput.setText(receipt.notes);

        viewModel.getFormLines().clear();
        for (Receipt.Item old : receipt.items) {
            viewModel.getFormLines().add(copyLine(old));
        }
        lineAdapter.notifyDataSetChanged();
        refreshLines();
    }

    private Receipt.Item copyLine(Receipt.Item old) {
        Receipt.Item copy = new Receipt.Item();
        copy.productId = old.productId;
        copy.productVariantId = old.productVariantId;
        copy.productName = old.productName;
        copy.color = old.color;
        copy.size = old.size;
        copy.quantity = old.quantity;
        copy.unitCost = old.unitCost;
        return copy;
    }



    private void openPicker() {
        if (getChildFragmentManager().findFragmentByTag(TAG_PICKER) == null) {
            new VariantPickerSheet().show(getChildFragmentManager(), TAG_PICKER);
        }
    }


    @Override
    public void onVariantPicked(Product product, ProductVariant variant) {
        for (Receipt.Item line : viewModel.getFormLines()) {
            if (variant.getId().equals(line.productVariantId)) {
                Toast.makeText(requireContext(), "Biến thể này đã có trong phiếu", Toast.LENGTH_SHORT).show();
                return;
            }
        }
        Receipt.Item line = new Receipt.Item();
        line.productId = product.getId();
        line.productVariantId = variant.getId();
        line.productName = product.getName();
        line.color = variant.getColor();
        line.size = variant.getSize();
        line.quantity = 1;
        line.unitCost = 0;
        viewModel.getFormLines().add(line);
        lineAdapter.notifyDataSetChanged();
        refreshLines();
    }


    private void refreshLines() {
        boolean isEmpty = viewModel.getFormLines().isEmpty();
        binding.linesEmpty.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
        updateTotal();
    }


    private void updateTotal() {
        double total = 0;
        for (Receipt.Item line : viewModel.getFormLines()) {
            total += line.quantity * line.unitCost;
        }
        binding.totalText.setText(Formatters.vnd(total));
    }



    private void save() {
        String number = binding.numberInput.getText().toString().trim();
        String supplier = binding.supplierInput.getText().toString().trim();
        String notes = binding.notesInput.getText().toString().trim();


        boolean valid = true;
        valid &= requireNotEmpty(binding.numberLayout, number);
        valid &= requireNotEmpty(binding.supplierLayout, supplier);
        if (!valid) {
            return;
        }
        if (!areLinesValid()) {
            return;
        }


        Receipt.Request request = Receipt.buildRequest(number, supplier, notes.isEmpty() ? null : notes,
                Receipt.PENDING, viewModel.getFormLines());
        viewModel.saveReceipt(receiptId, request);
    }


    private boolean areLinesValid() {
        List<Receipt.Item> lines = viewModel.getFormLines();
        if (lines.isEmpty()) {
            Toast.makeText(requireContext(), "Hãy thêm ít nhất một sản phẩm", Toast.LENGTH_SHORT).show();
            return false;
        }
        for (Receipt.Item line : lines) {
            if (line.quantity <= 0) {
                Toast.makeText(requireContext(), "Số lượng phải lớn hơn 0: " + line.productName,
                        Toast.LENGTH_SHORT).show();
                return false;
            }
        }
        return true;
    }


    private boolean requireNotEmpty(TextInputLayout layout, String value) {
        if (value.isEmpty()) {
            layout.setError("Không được để trống");
            return false;
        }
        layout.setError(null);
        return true;
    }

    private void showSaveResult(@Nullable Resource<String> result) {
        if (result == null) {
            return;
        }
        switch (result.status) {
            case LOADING:
                binding.saveButton.setLoading(true);
                break;
            case SUCCESS:
                binding.saveButton.setLoading(false);
                viewModel.clearActionResult();
                Toast.makeText(requireContext(), result.data, Toast.LENGTH_SHORT).show();
                AdminNav.backWithChange(this);
                break;
            case ERROR:
                binding.saveButton.setLoading(false);
                viewModel.clearActionResult();
                Toast.makeText(requireContext(), result.message, Toast.LENGTH_LONG).show();
                break;
        }
    }
}