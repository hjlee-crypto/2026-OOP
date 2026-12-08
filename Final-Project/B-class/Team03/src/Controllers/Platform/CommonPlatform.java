
package Controllers.Platform;

import Controllers.AccountManager.AccountInteractable;
import Controllers.AccountManager.AccountLoginable;
import Controllers.ChannelManager.ChannelInteractable;
import Controllers.LogPrintable;
import Controllers.VideoManager.VideoInteractable;

import Entities.Account.Account;
import Entities.Video.Video;

// Boundary에 제공할 플랫폼의 공통 기능을 정의합니다.
public abstract class CommonPlatform<
        AccountType extends Account,
        VideoType extends Video
        >
        implements AccountLoginable, AccountInteractable,
        VideoInteractable<VideoType>,
        ChannelInteractable, LogPrintable {

}
