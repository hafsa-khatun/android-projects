package com.example.tailormanagement.adapter;

import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.recyclerview.widget.RecyclerView;
import com.example.tailormanagement.R;
import com.example.tailormanagement.PaymentActivity;
import com.example.tailormanagement.models.Order;
import com.google.android.material.button.MaterialButton;
import java.util.List;

public class OrderAdapter extends RecyclerView.Adapter<OrderAdapter.ViewHolder> {

    private Context context;
    private List<Order> list;

    public OrderAdapter(Context context, List<Order> list) {
        this.context = context;
        this.list = list;
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvCustName, tvDates, tvStatus;
        MaterialButton btnPay;

        public ViewHolder(View itemView) {
            super(itemView);
            tvCustName = itemView.findViewById(R.id.tvOrderCustName);
            tvDates = itemView.findViewById(R.id.tvOrderDates);
            tvStatus = itemView.findViewById(R.id.tvOrderStatus);
            btnPay = itemView.findViewById(R.id.btnPayNow);
        }
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_order, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {
        Order o = list.get(position);
        holder.tvCustName.setText(o.getCustomerName());
        holder.tvDates.setText("Order: " + o.getOrderDate() + " | Delivery: " + o.getDeliveryDate());
        holder.tvStatus.setText("Status: " + o.getStatus());

        holder.btnPay.setOnClickListener(v -> {
            Intent intent = new Intent(context, PaymentActivity.class);
            intent.putExtra("ORDER_ID", o.getId());
            intent.putExtra("CUST_NAME", o.getCustomerName());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }
}
