import React, { useState } from 'react';
import { View, Text, TextInput, Pressable, ScrollView, KeyboardAvoidingView, Platform, StyleSheet } from 'react-native';
import { SafeAreaView } from 'react-native-safe-area-context';
import { Ionicons } from '@expo/vector-icons';

const ideas = [
  { icon: 'bulb-outline' as const, title: 'Trouver une idée', subtitle: 'Explore de nouvelles possibilités' },
  { icon: 'code-slash-outline' as const, title: 'Écrire du code', subtitle: 'Construis quelque chose de nouveau' },
  { icon: 'document-text-outline' as const, title: 'Rédiger', subtitle: 'Transforme tes idées en mots' },
  { icon: 'school-outline' as const, title: 'Apprendre', subtitle: 'Comprends un sujet simplement' },
];
export default function HomeScreen() {
  const [prompt, setPrompt] = useState('');
  const [messages, setMessages] = useState<{id:number;text:string}[]>([]);
  const send = () => { const value = prompt.trim(); if (!value) return; setMessages(p => [...p, {id:Date.now(),text:value}]); setPrompt(''); };
  const choose = (title:string) => setPrompt(title === 'Trouver une idée' ? 'Aide-moi à trouver une idée originale.' : title === 'Écrire du code' ? 'Aide-moi à écrire du code.' : title === 'Rédiger' ? 'Aide-moi à rédiger un texte.' : 'Aide-moi à apprendre un nouveau sujet.');
  return <SafeAreaView style={s.safe} edges={['top','left','right']}><KeyboardAvoidingView style={s.root} behavior={Platform.OS==='ios'?'padding':undefined}>
    <View style={s.header}><Ionicons name="menu-outline" size={25} color="#fff"/><Text style={s.brand}>ASTRA <Text style={{color:'#aaa',fontWeight:'400'}}>AI</Text></Text><Ionicons name="person-circle-outline" size={25} color="#fff"/></View>
    <ScrollView style={{flex:1}} contentContainerStyle={s.content} keyboardShouldPersistTaps="handled">
      {messages.length===0 ? <View style={s.welcome}><View style={s.mark}><Ionicons name="sparkles" size={48} color="#fff"/></View><Text style={s.eyebrow}>VOTRE ASSISTANT INTELLIGENT</Text><Text style={s.heading}>Bonjour.</Text><Text style={s.sub}>Que pouvons-nous imaginer ensemble aujourd’hui ?</Text>
      {ideas.map(x=><Pressable key={x.title} style={s.idea} onPress={()=>choose(x.title)}><View style={s.ideaIcon}><Ionicons name={x.icon} size={20} color="#eee"/></View><View style={{flex:1}}><Text style={s.ideaTitle}>{x.title}</Text><Text style={s.ideaSub}>{x.subtitle}</Text></View><Ionicons name="arrow-up-outline" size={17} color="#777"/></Pressable>)}</View>
      : <View style={{gap:14,paddingTop:20}}>{messages.map(m=><View key={m.id} style={s.bubble}><Text style={s.message}>{m.text}</Text></View>)}<Text style={s.notice}>ASTRA AI est un prototype. La connexion à un véritable modèle IA sera ajoutée dans une prochaine étape.</Text></View>}
    </ScrollView>
    <View style={s.composer}><TextInput value={prompt} onChangeText={setPrompt} placeholder="Écris à ASTRA..." placeholderTextColor="#777" style={s.input} multiline maxLength={4000}/><Pressable onPress={send} style={s.send}><Ionicons name="arrow-up" size={21} color="#080808"/></Pressable></View>
    <Text style={s.disclaimer}>ASTRA AI peut faire des erreurs. Vérifie les informations importantes.</Text>
    <View style={s.nav}><View style={s.navItem}><Ionicons name="chatbubble-ellipses" size={20} color="#fff"/><Text style={s.navText}>Chat</Text></View><View style={s.navItem}><Ionicons name="compass-outline" size={20} color="#777"/><Text style={s.navText}>Explorer</Text></View><View style={s.navItem}><Ionicons name="library-outline" size={20} color="#777"/><Text style={s.navText}>Bibliothèque</Text></View></View>
  </KeyboardAvoidingView></SafeAreaView>;
}
const s=StyleSheet.create({safe:{flex:1,backgroundColor:'#050505'},root:{flex:1,backgroundColor:'#050505'},header:{height:58,paddingHorizontal:20,flexDirection:'row',alignItems:'center',justifyContent:'space-between',borderBottomWidth:1,borderBottomColor:'#202020'},brand:{color:'#fff',fontSize:18,fontWeight:'800',letterSpacing:2},content:{flexGrow:1,paddingHorizontal:22,paddingBottom:20},welcome:{alignItems:'center',paddingTop:34},mark:{width:104,height:104,borderRadius:30,borderWidth:1,borderColor:'#303030',backgroundColor:'#101010',alignItems:'center',justifyContent:'center',marginBottom:24},eyebrow:{color:'#999',fontSize:10,letterSpacing:2.2,fontWeight:'700',marginBottom:12},heading:{color:'#fff',fontSize:40,fontWeight:'700'},sub:{color:'#aaa',fontSize:15,textAlign:'center',lineHeight:23,marginTop:8,marginBottom:28,maxWidth:300},idea:{width:'100%',minHeight:68,borderRadius:16,borderWidth:1,borderColor:'#292929',backgroundColor:'#0e0e0e',flexDirection:'row',alignItems:'center',paddingHorizontal:13,gap:12,marginBottom:10},ideaIcon:{width:38,height:38,borderRadius:12,backgroundColor:'#1b1b1b',alignItems:'center',justifyContent:'center'},ideaTitle:{color:'#f1f1f1',fontSize:14,fontWeight:'600'},ideaSub:{color:'#888',fontSize:11,marginTop:3},composer:{minHeight:58,marginHorizontal:16,borderRadius:20,borderWidth:1,borderColor:'#3a3a3a',backgroundColor:'#111',flexDirection:'row',alignItems:'center',paddingHorizontal:12,gap:8},input:{flex:1,color:'#fff',fontSize:15,maxHeight:110,paddingVertical:10},send:{width:38,height:38,borderRadius:19,backgroundColor:'#f4f4f4',alignItems:'center',justifyContent:'center'},disclaimer:{color:'#777',textAlign:'center',fontSize:10,marginTop:9,marginBottom:8},nav:{height:62,borderTopWidth:1,borderTopColor:'#202020',flexDirection:'row',alignItems:'center',justifyContent:'space-around'},navItem:{alignItems:'center',gap:4},navText:{color:'#aaa',fontSize:10},bubble:{alignSelf:'flex-end',maxWidth:'88%',borderRadius:18,padding:14,backgroundColor:'#252525'},message:{color:'#fff',fontSize:15,lineHeight:22},notice:{color:'#888',fontSize:12,lineHeight:18,marginTop:12}});
