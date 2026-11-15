package com.capeops.engine

import com.capeops.engine.model.*
import kotlinx.serialization.encodeToString
import kotlinx.serialization.decodeFromString
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class ArchiveMathTest {
    private val initial=CampaignEngine.initial()
    private fun finished()=ShiftState(initial.roster,emptyList(),cash=5000,reputation=300,safety=80.0,finished=true,successes=1)

    @Test fun settlementArchivesOnceAndCannotAwardLicenseTwice() {
        val c=initial.copy(day=14,alp=10)
        val closed=CampaignEngine.evening(c,finished())
        assertEquals(1,closed.archive.size);assertEquals(Outcome.PLAYING,closed.outcome);assertEquals(14,closed.milestoneDay)
        assertEquals(closed,CampaignEngine.evening(closed,finished()))
        assertEquals(closed.alp,closed.archive.single().alp)
    }
    @Test fun laterRosterAndEconomyChangesDoNotAlterTheClosedReport() {
        val closed=CampaignEngine.evening(initial,finished())
        val snapshot=closed.archive.single()
        val later=CampaignEngine.next(closed).copy(cash=1,roster=closed.roster.map{it.copy(salary=999,stats=Stats.all(10.0))})
        assertEquals(snapshot,later.archive.single())
        assertEquals(75,ReportMath.settlement(ArchiveMath.view(snapshot),snapshot.shift).payroll)
        assertNotEquals(later.cash,snapshot.cash)
    }
    @Test fun endlessRetentionKeepsTheLatestThirtyWithoutRecursiveCampaigns() {
        var c=initial.copy(mode=Mode.ENDLESS)
        for(day in 1..35)c=ArchiveMath.record(c.copy(day=day),finished())
        assertEquals(30,c.archive.size);assertEquals(6,c.archive.first().day);assertEquals(35,c.archive.last().day)
        val serialized=Json.encodeToString(c)
        assertEquals(1,Regex("\\\"archive\\\"").findAll(serialized).count())
        assertEquals(c,Json.decodeFromString<CampaignState>(serialized))
        assertTrue(ArchiveMath.view(c.archive.first()).archive.isEmpty())
    }
    @Test fun importingAnAlreadySettledLegacyReportDoesNotPayAgain() {
        val settled=initial.copy(cash=2800,reputation=50,alp=400)
        val imported=ArchiveMath.record(settled,finished())
        assertEquals(settled.cash,imported.cash);assertEquals(settled.reputation,imported.reputation);assertEquals(settled.alp,imported.alp)
        assertEquals(imported,ArchiveMath.record(imported,finished()))
    }
    @Test(expected=IllegalArgumentException::class) fun activeShiftCannotBeArchived() {
        ArchiveMath.record(initial,finished().copy(finished=false))
    }
    @Test fun legacyCampaignsDefaultToAnEmptyArchive() {
        val old=Json.decodeFromString<CampaignState>("""{"cash":1234,"roster":[]} """)
        assertEquals(1234,old.cash);assertTrue(old.archive.isEmpty())
    }
}
