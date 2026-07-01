package com.bazylev.bookshop.controller.command;

import com.bazylev.bookshop.controller.command.impl.AddBookCommand;
import com.bazylev.bookshop.controller.command.impl.CancelOrderCommand;
import com.bazylev.bookshop.controller.command.impl.ConfirmOrderCommand;
import com.bazylev.bookshop.controller.command.impl.DeleteBookCommand;
import com.bazylev.bookshop.controller.command.impl.EditBookCommand;
import com.bazylev.bookshop.controller.command.impl.ListBooksCommand;
import com.bazylev.bookshop.controller.command.impl.ListOrdersCommand;
import com.bazylev.bookshop.controller.command.impl.PlaceOrderCommand;
import com.bazylev.bookshop.controller.command.impl.ShowBookFormCommand;
import com.bazylev.bookshop.controller.command.impl.SignInCommand;
import com.bazylev.bookshop.controller.command.impl.SignOutCommand;
import com.bazylev.bookshop.controller.command.impl.SignUpCommand;
import com.bazylev.bookshop.controller.command.impl.UnknownCommand;

public final class CommandFactory {

  private CommandFactory() {}

  public static Command of(String action) {
    if (action == null || action.isBlank()) {
      return new UnknownCommand();
    }
    return switch (action.strip().toLowerCase()) {
      case "sign_in"        -> new SignInCommand();
      case "sign_up"        -> new SignUpCommand();
      case "sign_out"       -> new SignOutCommand();
      case "list_books"     -> new ListBooksCommand();
      case "add_book"       -> new AddBookCommand();
      case "show_book_form" -> new ShowBookFormCommand();
      case "edit_book"      -> new EditBookCommand();
      case "delete_book"    -> new DeleteBookCommand();
      case "list_orders"    -> new ListOrdersCommand();
      case "place_order"    -> new PlaceOrderCommand();
      case "cancel_order"   -> new CancelOrderCommand();
      case "confirm_order"  -> new ConfirmOrderCommand();
      default               -> new UnknownCommand();
    };
  }
}
