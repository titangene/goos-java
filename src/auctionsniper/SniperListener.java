package auctionsniper;

import java.util.EventListener;

public interface SniperListener extends EventListener {
    void sniperLost();
    void sniperBidding(SniperSnapshot snapshot);
    void sniperWinning();
    void sniperWon();
}
