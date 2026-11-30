// import React,{ useState } from 'react'
// import { useNavigate } from 'react-router-dom'
// import './components/loginButton.tsx'
import {useTranslation} from "react-i18next";
import Header from '../components/Header.tsx';
import Footer from '../components/Footer.tsx';

export default function SettingsPage() {
    const { t } = useTranslation();

    return (
        <div className="bg-[url(../../public/xp.jpeg)] bg-cover flex flex-col min-h-screen">
            <Header />
            <div className="flex flex-1 items-center justify-center font-mono flex-1">

                <div className="p-2 m-2 w-full max-w-2xl flex flex-col items-center justify-center border border-[#0059E4] border-4 rounded-lg bg-[#AFCEFA]">
                    <div className="m-2 flex items-center text-center text-[#0059E4] text-xl font-bold text-shadow-[#0059E4]/30 text-shadow-lg">
                        User Settings
                    </div>

                    <div className="p-4 grid grid-cols-2 grid-rows-[repeat(4,auto)] gap-8">

                        <div className="pr-4 ">
                            <b className="text-sm text-[#0059E4]">
                                Profile Information
                            </b>
                            <p className="text-xs">
                                Update your profile information
                            </p>
                        </div>

                        <form
                            //onSubmit={handleSubmit}
                            className=""
                        >

                            <div className="mb-2 w-full">
                                <label htmlFor="name" className="text-xs">
                                    Name
                                </label>
                                <input
                                    id="name"
                                    type="text"
                                    //value={name}
                                    //onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    required
                                />
                            </div>

                            <div className="mb-2 w-full">
                                <label htmlFor="username" className="text-xs">
                                    Username
                                </label>
                                <input
                                    id="username"
                                    type="text"
                                    //value={username}
                                    //onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    required
                                />
                            </div>

                            <div className="mb-2 w-full">
                                <label htmlFor="email" className="text-xs">
                                    Email address
                                </label>
                                <input
                                    id="email"
                                    type="email"
                                    //value={email}
                                    //onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    required
                                />
                            </div>

                            <button
                                type="submit"
                                //disabled={isLoading}
                                className="p-2 mt-2 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                                Save
                            </button>

                        </form>


                        <div className="pr-4 ">
                            <b className="text-sm text-[#0059E4]">
                                Password
                            </b>
                            <p className="text-xs">
                                Update your password
                            </p>
                        </div>

                        <form
                            //onSubmit={handleSubmit}
                            className=""
                        >

                            <div className="mb-2 w-full">
                                <label htmlFor="currentPassword" className="text-xs">
                                    Current Password
                                </label>
                                <input
                                    id="currentPassword"
                                    type="password"
                                    //value={currentPassword}
                                    //onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    required
                                />
                            </div>

                            <div className="mb-2 w-full">
                                <label htmlFor="newPassword" className="text-xs">
                                    New Password
                                </label>
                                <input
                                    id="newPassword"
                                    type="password"
                                    //value={newPassword}
                                    //onChange={(e: React.ChangeEvent<HTMLInputElement>) => setEmail(e.target.value)}
                                    className="p-2 w-full bg-white border border-black rounded-sm text-center text-xs"
                                    required
                                />
                            </div>

                            <button
                                type="submit"
                                //disabled={isLoading}
                                className="p-2 mt-2 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                                Save
                            </button>

                        </form>


                        <div className="pr-4 ">
                            <b className="text-sm text-[#0059E4]">
                                Two-factor authentication
                            </b>
                            <p className="text-xs">
                                Add an extra layer of security
                            </p>
                        </div>

                        <div className="">
                            <p className="text-xs text-justify">
                                Two-factor authentication is a security system that requires more than one form of authentication from independent categories of credentials.
                            </p>
                            <button
                                type="submit"
                                //disabled={isLoading}
                                className="p-2 mt-4 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-gray-400 hover:text-[#0059E4]">
                                Enable
                            </button>
                        </div>

                        <div className="pr-4 ">
                            <b className="text-sm text-[#0059E4]">
                                Danger Zone
                            </b>
                            <p className="text-xs">
                                Delete your account
                            </p>
                        </div>

                        <div className="w-full ">
                            <p className="text-xs text-justify">
                                Once you delete your account, there is no going back. All of your information will be lost. Before you go, please download your information.
                            </p>
                            <button
                                type="submit"
                                //disabled={isLoading}
                                className="p-2 mt-4 rounded-sm bg-[#0059E4] text-sm font-semibold text-gray-200 hover:bg-red-800 hover:text-black">
                                Delete account
                            </button>
                        </div>
                    </div>


                </div>

            </div>
            <Footer />
        </div>
    );
}