package io.davidosemwota.supes.network

class SupesNetworkException : Exception {
    public constructor() : super("Network error. Something went wrong")
    public constructor(message: String?) : super(message)
}