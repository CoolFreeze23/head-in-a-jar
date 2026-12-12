package com.coolfreeze23.headinajar.gametest;

import com.coolfreeze23.headinajar.HeadInAJar;
import com.coolfreeze23.headinajar.clarity.Memos;
import com.coolfreeze23.headinajar.heritage.FragmentItem;
import com.coolfreeze23.headinajar.heritage.PreviousTenants;
import io.netty.channel.embedded.EmbeddedChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.gametest.framework.GameTest;
import net.minecraft.gametest.framework.GameTestHelper;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.network.protocol.game.ClientboundSystemChatPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.neoforged.neoforge.gametest.GameTestHolder;
import net.neoforged.neoforge.gametest.PrefixGameTestTemplate;

@GameTestHolder(HeadInAJar.MOD_ID)
@PrefixGameTestTemplate(false)
public class ArchiveClosureGameTests {
    /** Only count closing slips sent directly to chat, independent of memo settings or handbook edition. */
    private static int slips(ServerPlayer p) {
        var channel = (EmbeddedChannel) p.connection.getConnection().channel();
        int count = 0;
        for (Object packet; (packet = channel.readOutbound()) != null; ) {
            if (packet instanceof ClientboundSystemChatPacket line && !line.overlay()
                    && line.content().getContents() instanceof TranslatableContents text
                    && text.getKey().equals("doris.headinajar.receivers")) count++;
        }
        return count;
    }

    private static void read(GameTestHelper h, ServerPlayer p, int number, boolean sneak) {
        var record = FragmentItem.numbered(number);
        p.setItemInHand(InteractionHand.MAIN_HAND, record);
        p.setShiftKeyDown(sneak);
        record.use(h.getLevel(), p, InteractionHand.MAIN_HAND);
        h.assertTrue(record.getCount() == 1, "filing consumed a record");
    }

    @GameTest(template = "platform")
    public static void closingSlipRequiresAllTwelveAndReplaysOnRequest(GameTestHelper h) {
        var reader = TestPlayers.at(h, "Archivist", new BlockPos(5, 2, 5));
        var colleague = TestPlayers.at(h, "Colleague", new BlockPos(7, 2, 5));
        try {
            for (int n = 12; n > 1; n--) read(h, reader, n, false);
            read(h, reader, 12, true);
            h.assertValueEqual(slips(reader), 0, "the highest numbered page or a duplicate revealed the ending");
            h.assertTrue(SawTableGameTests.earned(h, reader, PreviousTenants.PRIOR_ART), "no Prior Art without a branch visit");
            h.assertFalse(SawTableGameTests.earned(h, reader, PreviousTenants.COMPANY_HISTORY), "closed at eleven");
            read(h, reader, 1, true);
            h.assertValueEqual(slips(reader), 1, "the twelfth distinct reading must send the receipt once");
            h.assertTrue(SawTableGameTests.earned(h, reader, PreviousTenants.COMPANY_HISTORY), "missing closing pages");
            read(h, reader, 4, false);
            h.assertValueEqual(slips(reader), 0, "ordinary rereading repeated the ending");
            read(h, reader, 9, true);
            h.assertValueEqual(slips(reader), 1, "a different filed page could not replay the slip");
            h.assertValueEqual(Memos.told(reader, Memos.Memo.DORIS_FILE), 1, "replay repeated the DOLORES memo");
            read(h, colleague, 9, true);
            read(h, colleague, 9, true);
            h.assertValueEqual(slips(colleague), 0, "another reader received the closing slip");
            h.assertValueEqual(PreviousTenants.count(colleague), 1, "another reader inherited the archive");
        } finally {
            reader.server.getPlayerList().remove(reader);
            colleague.server.getPlayerList().remove(colleague);
        }
        h.succeed();
    }
}
