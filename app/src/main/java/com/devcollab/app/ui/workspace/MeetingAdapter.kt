// Fills the meeting cards. One adapter shows the upcoming meetings, another the past ones.
package com.devcollab.app.ui.workspace

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.core.view.isVisible
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.devcollab.app.R
import com.devcollab.app.databinding.ItemMeetingBinding
import com.devcollab.app.models.Meeting
import com.devcollab.app.utils.dateTime
import com.devcollab.app.utils.openLink
import com.devcollab.app.utils.showTextOrHide
import java.time.Instant

class MeetingAdapter(private val isPast: Boolean, private val onCancelClick: (Meeting) -> Unit) :
    ListAdapter<Meeting, MeetingAdapter.MeetingHolder>(MeetingDiff) {

    class MeetingHolder(val binding: ItemMeetingBinding) : RecyclerView.ViewHolder(binding.root)

    private var myId: String? = null
    private var isOwner = false

    // Only the organiser and the project owner can cancel a meeting
    fun setRights(newMyId: String?, newIsOwner: Boolean) {
        myId = newMyId
        isOwner = newIsOwner
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MeetingHolder {
        val inflater = LayoutInflater.from(parent.context)
        return MeetingHolder(ItemMeetingBinding.inflate(inflater, parent, false))
    }

    override fun onBindViewHolder(holder: MeetingHolder, position: Int) {
        val meeting = getItem(position)
        val binding = holder.binding
        val context = holder.itemView.context
        val organiser = meeting.createdBy

        binding.titleText.text = meeting.title
        binding.timeText.text = dateTime(meeting.startsAt)
        binding.infoText.text = context.getString(
            R.string.meeting_info, meeting.durationMins, organiser?.name ?: context.getString(R.string.deleted_user)
        )
        showTextOrHide(binding.agendaText, meeting.agenda)
        binding.liveText.isVisible = meeting.isLive(Instant.now())

        val isMine = organiser != null && organiser.id == myId
        binding.joinButton.isVisible = !isPast
        binding.cancelButton.isVisible = !isPast && (isMine || isOwner)
        binding.joinButton.setOnClickListener { openLink(context, meeting.meetUrl) }
        binding.cancelButton.setOnClickListener { onCancelClick(meeting) }
    }

    object MeetingDiff : DiffUtil.ItemCallback<Meeting>() {
        override fun areItemsTheSame(old: Meeting, new: Meeting) = old.id == new.id
        override fun areContentsTheSame(old: Meeting, new: Meeting) = old == new
    }
}
