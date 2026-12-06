package com.sync.notify

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LogAdapter(private val items: List<LogItem>):
 RecyclerView.Adapter<LogAdapter.VH>() {

 class VH(view: View): RecyclerView.ViewHolder(view) {
 val title: TextView = view.findViewById(R.id.txtTitle)
 val text: TextView = view.findViewById(R.id.txtText)
 val time: TextView = view.findViewById(R.id.txtTime)
 }

 override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): VH {
 val v = LayoutInflater.from(parent.context).inflate(R.layout.item_log, parent, false)
 return VH(v)
 }

 override fun onBindViewHolder(holder: VH, position: Int) {
 val item = items[position]
 holder.title.text = "[${item.type}] ${item.title}"
 holder.text.text = item.text
 holder.time.text = DataStore.formatTime(item.time)
 }

 override fun getItemCount(): Int = items.size
}
