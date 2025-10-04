package com.example.demo.service;

import com.example.demo.model.Voucher;
import com.example.demo.repository.VoucherRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class VoucherService {

    private final VoucherRepository voucherRepository;

    public VoucherService(VoucherRepository voucherRepository) {
        this.voucherRepository = voucherRepository;
    }

    // Lấy tất cả vouchers
    public List<Voucher> getAllVouchers() {
        return voucherRepository.findAll(); // chú ý: findAll() chứ không phải findALL()
    }

    // Lấy voucher theo ID
    public Optional<Voucher> getVoucherById(Long id) {
        return voucherRepository.findById(id);
    }

    // Tạo mới voucher
    public Voucher createVoucher(Voucher voucher) {
        return voucherRepository.save(voucher);
    }

    // Cập nhật voucher
    public Voucher updateVoucher(Long id, Voucher voucherDetails) {
        return voucherRepository.findById(id)
                .map(v -> {
                    v.setCode(voucherDetails.getCode());
                    v.setType(voucherDetails.getType());
                    v.setDiscount(voucherDetails.getDiscount());
                    v.setExpiry(voucherDetails.getExpiry());
                    return voucherRepository.save(v);
                })
                .orElseThrow(() -> new RuntimeException("Voucher not found"));
    }

    // Xóa voucher
    public void deleteVoucher(Long id) {
        voucherRepository.deleteById(id);
    }
}

