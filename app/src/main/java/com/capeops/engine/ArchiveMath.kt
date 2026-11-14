package com.capeops.engine

import com.capeops.engine.model.*

object ArchiveMath {
    const val LIMIT=30

    /** Input is an already settled campaign. Capturing a report never pays salaries or awards ALP again. */
    fun record(c: CampaignState,s: ShiftState): CampaignState {
        require(s.finished)
        if(c.archive.any{it.day==c.day && it.mode==c.mode})return c
        val entry=ArchivedShift(c.day,c.mode,c.cash,c.reputation,c.safety,c.debtDays,c.roster.toList(),c.capacity,c.alp,c.outcome,s)
        return c.copy(archive=(c.archive+entry).sortedBy{it.day}.takeLast(LIMIT))
    }

    /** Flat report view: no nested archives or reference to the agency's current roster. */
    fun view(entry: ArchivedShift)=CampaignState(day=entry.day,cash=entry.cash,reputation=entry.reputation,
        safety=entry.safety,debtDays=entry.debtDays,roster=entry.roster,capacity=entry.capacity,
        active=entry.shift.heroes.map{it.id},mode=entry.mode,outcome=entry.outcome,alp=entry.alp,
        pairs=entry.shift.pairs,hq=entry.shift.hq,dispatcher=entry.shift.dispatcher)
}
