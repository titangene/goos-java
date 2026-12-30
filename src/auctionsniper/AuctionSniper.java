package auctionsniper;

public class AuctionSniper implements AuctionEventListener {
    private final Auction auction;
    private final SniperListener sniperListener;
    private SniperSnapshot snapshot;

    private boolean isWinning = false;

    public AuctionSniper(String itemId, Auction auction, SniperListener sniperListener) {
        this.auction = auction;
        this.sniperListener = sniperListener;
        this.snapshot = new SniperSnapshot(itemId, 0, 0, SniperState.JOINING);
    }

    @Override
    public void auctionClosed() {
        if (isWinning) {
            sniperListener.sniperWon();
        } else {
            sniperListener.sniperLost();
        }
    }

    @Override
    public void currentPrice(int price, int increment, PriceSource priceSource) {
        isWinning = priceSource == PriceSource.FromSniper;
        if (isWinning) {
            snapshot = new SniperSnapshot(
                snapshot.itemId, price, snapshot.lastBid, SniperState.WINNING
            );
            sniperListener.sniperStateChanged(snapshot);
        } else {
            int bid = price + increment;
            auction.bid(bid);
            snapshot = new SniperSnapshot(
                snapshot.itemId, price, bid, SniperState.BIDDING
            );
            sniperListener.sniperStateChanged(snapshot);
        }
    }
}
