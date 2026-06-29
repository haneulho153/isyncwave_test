package com.imedisync.isyncwave.model.network

abstract class NPResponseHandlerV2 : INetworkCallbackV2 { /*@Override
    public final void handleMessage(final Message msg) {
		switch (msg.what) {
    		case INetworkCallback.SUCCESS_STATUS:
    			onSuccess((ResponseModel) msg.obj);
    			break;
			case INetworkCallback.FAILURE_STATUS_AUTH_TOKEN_INVALID:
				onUnAuthorization();
				break;
			case INetworkCallback.FAILURE_STATUS_SERVER_ERROR:
				onServerError((ResponseModel) msg.obj);
				break;
			case INetworkCallback.FAILURE_NETWORK_CONNECT_FAILED:
				onNetworkConnectFailed();
				break;
    		case INetworkCallback.FAILURE_STATUS:
				onServerError(null);
//    			onFailure((Exception) msg.obj);
    			break;
    		default:
    			super.handleMessage(msg);
    			break;
		}
	}*/
}