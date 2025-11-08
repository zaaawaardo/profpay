package com.example.profpay;

import android.content.Context;
import android.content.Intent;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.ViewHolder> {
    private List<classes> classList;
    private Context context;

    public ClassAdapter(Context context, List<classes> classList) {
        this.context = context;
        this.classList = classList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_class, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        classes c = classList.get(position);

        holder.name.setText(c.getName());
        holder.price.setText("Price: " + c.getPrice());
        holder.sessions.setText("Classes: " + c.getClasses_n());
        holder.type.setText(c.isMonthly() ? "Monthly" : "Single");


        holder.btnViewStudents.setOnClickListener(v -> {
            Intent intent = new Intent(context, StudentListActivity.class);
            intent.putExtra("class_id", c.getId());
            intent.putExtra("class_number", c.getClasses_n());
            intent.putExtra("class_name", c.getName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return classList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView name, price, sessions, type;
        Button btnViewStudents;

        public ViewHolder(@NonNull View itemView) {
            super(itemView);
            name = itemView.findViewById(R.id.className);
            price = itemView.findViewById(R.id.classPrice);
            sessions = itemView.findViewById(R.id.classSessions);
            type = itemView.findViewById(R.id.classType);
            btnViewStudents = itemView.findViewById(R.id.btnViewStudents);
        }
    }
}
