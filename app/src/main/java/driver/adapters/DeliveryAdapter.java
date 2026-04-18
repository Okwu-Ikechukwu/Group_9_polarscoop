package driver.adapters;

import android.content.Context;
import android.graphics.Color;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.LinearLayout;
import android.widget.TextView;

import com.example.group_9_polar_scoop.R;
import driver.database.DatabaseHelper;
import driver.models.Delivery;
import driver.models.OrderItem;

import java.util.List;

/**
 * Custom BaseAdapter for the delivery list (ListView).
 * Each row shows store name, address, item count, and status badge.
 * The card background changes colour depending on delivery status.
 */
public class DeliveryAdapter extends BaseAdapter {

    private final Context          context;
    private final List<Delivery>   deliveries;
    private final DatabaseHelper   dbHelper;
    private final LayoutInflater   inflater;

    public DeliveryAdapter(Context context, List<Delivery> deliveries, DatabaseHelper dbHelper) {
        this.context    = context;
        this.deliveries = deliveries;
        this.dbHelper   = dbHelper;
        this.inflater   = LayoutInflater.from(context);
    }

    @Override public int     getCount()              { return deliveries.size(); }
    @Override public Object  getItem(int pos)         { return deliveries.get(pos); }
    @Override public long    getItemId(int pos)       { return deliveries.get(pos).getId(); }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_delivery, parent, false);
            holder = new ViewHolder();
            holder.cardContainer = convertView.findViewById(R.id.cardContainer);
            holder.tvStoreName   = convertView.findViewById(R.id.tvStoreName);
            holder.tvAddress     = convertView.findViewById(R.id.tvAddress);
            holder.tvItemCount   = convertView.findViewById(R.id.tvItemCount);
            holder.tvStatus      = convertView.findViewById(R.id.tvStatus);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Delivery delivery = deliveries.get(position);

        // --- Store name & address ---
        holder.tvStoreName.setText(delivery.getStoreName());
        holder.tvAddress.setText(delivery.getAddress());

        // --- Item count ---
        List<OrderItem> items = dbHelper.getItemsForDelivery(delivery.getId());
        int totalQty = 0;
        for (OrderItem item : items) totalQty += item.getQuantity();
        holder.tvItemCount.setText(items.size() + " item type(s) · " + totalQty + " tubs total");

        // --- Status badge text & colour ---
        String status = delivery.getStatus();
        holder.tvStatus.setText(status);

        switch (status) {
            case Delivery.STATUS_DELIVERED:
                holder.tvStatus.getBackground().setTint(
                        context.getResources().getColor(R.color.statusDelivered));
                holder.cardContainer.setBackground(
                        context.getResources().getDrawable(R.drawable.item_bg_delivered));
                break;

            case Delivery.STATUS_FAILED:
                holder.tvStatus.getBackground().setTint(
                        context.getResources().getColor(R.color.statusFailed));
                holder.cardContainer.setBackground(
                        context.getResources().getDrawable(R.drawable.item_bg_failed));
                break;

            default: // PENDING
                holder.tvStatus.getBackground().setTint(
                        context.getResources().getColor(R.color.statusPending));
                holder.cardContainer.setBackground(
                        context.getResources().getDrawable(R.drawable.card_bg));
                break;
        }

        return convertView;
    }

    // ---------------------------------------------------------------
    // ViewHolder pattern — avoids repeated findViewById calls
    // ---------------------------------------------------------------
    private static class ViewHolder {
        LinearLayout cardContainer;
        TextView tvStoreName;
        TextView tvAddress;
        TextView tvItemCount;
        TextView tvStatus;
    }
}
