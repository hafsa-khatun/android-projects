package com.example.tailormanagement.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tailormanagement.R;
import com.example.tailormanagement.models.Payment;
import java.util.List;

public class PaymentAdapter extends RecyclerView.Adapter<PaymentAdapter.ViewHolder> {

    private Context context;
    private List<Payment> list;

    public PaymentAdapter(Context context, List<Payment> list) {
        this.context = context;
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvOrderId, tvAmount, tvStatus;

        public ViewHolder(View itemView) {
            super(itemView);
            tvOrderId = itemView.findViewById(R.id.tvPayOrderId);
            tvAmount = itemView.findViewById(R.id.tvPayAmount);
            tvStatus = itemView.findViewById(R.id.tvPayStatus);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_payment, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Payment p = list.get(position);
        holder.tvOrderId.setText("Order #" + p.getOrderId());
        holder.tvAmount.setText("Total: " + p.getTotal() + " | Paid: " + p.getPaid() + " | Due: " + p.getDue());
        holder.tvStatus.setText("Status: " + p.getStatus());
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
