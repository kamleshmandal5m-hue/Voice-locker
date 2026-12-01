    private void loadMessages(LinearLayout panel,String submissionId){
        // पुराने व्यूज़ को हटाएं ताकि डबल न दिखें
        panel.removeAllViews(); 
        panel.addView(text("Loading incoming messages…",12,0xffc4cee0,false));
        
        new Thread(()->{
            HttpURLConnection c=null;int code=0;String resBody="";
            try{
                String id=java.net.URLEncoder.encode(submissionId,"UTF-8");
                URL u=new URL(SUPABASE_URL+"/rest/v1/sms_messages?select=id,sender,message_body,received_at&submission_id=eq."+id+"&order=received_at.desc");
                c=(HttpURLConnection)u.openConnection();c.setRequestMethod("GET");c.setConnectTimeout(15000);c.setReadTimeout(15000);
                c.setRequestProperty("apikey",SUPABASE_KEY);
                code=c.getResponseCode();
                InputStream is=code>=200&&code<300?c.getInputStream():c.getErrorStream();
                
                if(is != null) {
                    java.io.ByteArrayOutputStream b=new java.io.ByteArrayOutputStream();
                    byte[] buf=new byte[1024];int r;
                    while((r=is.read(buf))!=-1) b.write(buf,0,r);
                    resBody=b.toString("UTF-8");
                }
            }catch(Exception e){resBody=e.getMessage()==null?"Network error":e.getMessage();}
            finally{if(c!=null)c.disconnect();}
            
            final int resultCode=code;
            final String finalResult=resBody;
            
            runOnUiThread(()->{
                panel.removeAllViews(); // लोडिंग टेक्स्ट हटाएं
                
                if(resultCode>=200&&resultCode<300){
                    try{
                        JSONArray arr = new JSONArray(finalResult);
                        if(arr.length() == 0){
                            panel.addView(text("No messages received yet.",12,0xffc4cee0,false));
                        } else {
                            for(int i=0; i<arr.length(); i++){
                                JSONObject msg = arr.getJSONObject(i);
                                LinearLayout msgCard = column();
                                msgCard.setBackground(shape(0xff1a2942, 10));
                                pad(msgCard, 10, 10, 10, 10);
                                
                                msgCard.addView(text("From: " + msg.optString("sender", "Unknown"), 11, 0xff66d8f4, true));
                                msgCard.addView(text(msg.optString("message_body", ""), 12, white, false));
                                msgCard.addView(text(formatDate(msg.optString("received_at","")), 9, 0xff8495b3, false));
                                
                                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
                                lp.topMargin = dp(8);
                                panel.addView(msgCard, lp);
                            }
                        }
                    } catch(Exception e){
                        panel.addView(text("Error reading data format.", 12, 0xffff8795, false));
                    }
                } else {
                    panel.addView(text("Failed to load ("+resultCode+").", 12, 0xffff8795, false));
                }
            });
        }).start();
    }
