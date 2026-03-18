package com.example.computers;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.BaseAdapter;
import android.widget.TextView;
import java.util.List;

public class ProductAdapter extends BaseAdapter {
    private Context context;
    private List<Product> productList;
    private LayoutInflater inflater;

    public ProductAdapter(Context context, List<Product> productList) {
        this.context = context;
        this.productList = productList;
        this.inflater = LayoutInflater.from(context);
    }

    @Override
    public int getCount() {
        return productList.size();
    }

    @Override
    public Object getItem(int position) {
        return productList.get(position);
    }

    @Override
    public long getItemId(int position) {
        return position;
    }

    @Override
    public View getView(int position, View convertView, ViewGroup parent) {
        ViewHolder holder;

        if (convertView == null) {
            convertView = inflater.inflate(R.layout.item_product, parent, false);
            holder = new ViewHolder();
            holder.tvName = convertView.findViewById(R.id.tvName);
            holder.tvCategory = convertView.findViewById(R.id.tvCategory);
            holder.tvPrice = convertView.findViewById(R.id.tvPrice);
            holder.tvQuantity = convertView.findViewById(R.id.tvQuantity);
            convertView.setTag(holder);
        } else {
            holder = (ViewHolder) convertView.getTag();
        }

        Product product = productList.get(position);
        holder.tvName.setText(product.getName());
        holder.tvCategory.setText(product.getCategory());
        holder.tvPrice.setText(String.format("%.0f ₽", product.getPrice()));

        int quantity = product.getQuantity();
        holder.tvQuantity.setText("В наличии: " + quantity);

        // Цветовая индикация количества
        if (quantity == 0) {
            holder.tvQuantity.setTextColor(context.getColor(android.R.color.holo_red_dark));
        } else if (quantity < 5) {
            holder.tvQuantity.setTextColor(context.getColor(android.R.color.holo_orange_dark));
        } else {
            holder.tvQuantity.setTextColor(context.getColor(android.R.color.holo_green_dark));
        }

        return convertView;
    }

    private static class ViewHolder {
        TextView tvName, tvCategory, tvPrice, tvQuantity;
    }
}