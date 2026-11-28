package com.aeromeet.dto;
public record SignalMessage(String type,String sender,String target,String sdp,String candidate,String sdpMid,Integer sdpMLineIndex) {}
