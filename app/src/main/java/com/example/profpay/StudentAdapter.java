package com.example.profpay;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import android.widget.Filter;
import android.widget.Filterable;

import java.util.ArrayList;
import java.util.List;

public class StudentAdapter extends RecyclerView.Adapter<StudentAdapter.ViewHolder> implements Filterable {

    private List<students> studentList;
    private List<students> studentListFull; // all students
    private Context context;
    private int class_number;
    private boolean showOnlyUnpaid = false; // control unpaid filter

    public StudentAdapter(Context context, List<students> studentList, int class_number) {
        this.context = context;
        this.studentList = new ArrayList<>(studentList);
        this.class_number = class_number;
        this.studentListFull = new ArrayList<>(studentList);
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_student, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        students s = studentList.get(position);

        holder.name.setText(s.getF_name() + " " + s.getS_name());
        holder.phone.setText("📞 " + s.getPhone());

        // Payment status
        if (s.isPaid()) {
            holder.paymentStatus.setText("✅ Paid");
            holder.paymentStatus.setTextColor(0xFF4CAF50);
        } else {
            holder.paymentStatus.setText("❌ Not Paid");
            holder.paymentStatus.setTextColor(0xFFF44336);
        }

        holder.lastPay.setText("Last Pay: " + (s.getLastPay() == null ? "N/A" : s.getLastPay()));
        holder.attand.setText("Attendance: " + s.getAttend());

        // Pay
        holder.btnPay.setOnClickListener(v -> {
            sqlitehelper db = new sqlitehelper(context);
            String currentDate = new java.text.SimpleDateFormat("yyyy-MM-dd").format(new java.util.Date());

            db.insertPayment(s.getId_s(), s.getId_c(), s.getAttend(), currentDate);

            s.setLastPay(currentDate);
            s.setAttend(0);
            s.setPaid(true);

            notifyItemChanged(holder.getAdapterPosition());
        });

        // Attendance
        holder.btnAttand.setOnClickListener(v -> {
            sqlitehelper db = new sqlitehelper(context);
            db.markAttendance(s.getId_s(), s.getId_c());

            s.setAttend(s.getAttend() + 1);
            if (s.getAttend() >= class_number)
                s.setPaid(false);

            notifyItemChanged(holder.getAdapterPosition());
        });
    }

    @Override
    public int getItemCount() {
        return studentList.size();
    }

    // SEARCH FILTER
    @Override
    public Filter getFilter() {
        return studentFilter;
    }

    private final Filter studentFilter = new Filter() {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<students> filteredList = new ArrayList<>();

            String filterPattern = (constraint == null) ? "" : constraint.toString().toLowerCase().trim();

            for (students s : studentListFull) {
                // if unpaid filter is active → skip paid students
                if (showOnlyUnpaid && s.isPaid()) continue;

                String fullName = (s.getF_name() + " " + s.getS_name()).toLowerCase();
                if (filterPattern.isEmpty()
                        || fullName.contains(filterPattern)
                        || s.getPhone().toLowerCase().contains(filterPattern)) {
                    filteredList.add(s);
                }
            }

            FilterResults results = new FilterResults();
            results.values = filteredList;
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            studentList.clear();
            studentList.addAll((List<students>) results.values);
            notifyDataSetChanged();
        }
    };

    // 🟥 Filter: Show only unpaid students
    public void showOnlyUnpaid(boolean unpaidOnly) {
        this.showOnlyUnpaid = unpaidOnly;
        getFilter().filter(""); // re-run filter with current state
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, phone, paymentStatus, lastPay, attand;
        Button btnPay, btnAttand;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.studentName);
            phone = itemView.findViewById(R.id.studentPhone);
            paymentStatus = itemView.findViewById(R.id.studentPaymentStatus);
            lastPay = itemView.findViewById(R.id.studentLastPay);
            attand = itemView.findViewById(R.id.studentAttand);
            btnPay = itemView.findViewById(R.id.btnPay);
            btnAttand = itemView.findViewById(R.id.btnAttand);
        }
    }
}
