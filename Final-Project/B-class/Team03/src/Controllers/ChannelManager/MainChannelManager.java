package Controllers.ChannelManager;

import Controllers.AccountManager.CommonAccountManager;
import Controllers.DataManager.ChannelDataManager;
import Controllers.DataManager.SubscriptionDataManager;

import Entities.Account.Account;

public class MainChannelManager extends CommonChannelManager {

    public MainChannelManager(
            ChannelDataManager channelDataManager,
            SubscriptionDataManager subscriptionDataManager,
            CommonAccountManager<? extends Account> accountManager) {

        super(
                channelDataManager,
                subscriptionDataManager,
                accountManager
        );
    }
}